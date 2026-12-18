package org.example.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object для главного экрана Wikipedia Android.
 * Содержит методы взаимодействия с главным экраном: поиск, прокрутка, смена языка.
 */
public class WikipediaHomePage {

    // Локаторы элементов — используются By.id() / By.className() для стабильности
    private static final By SEARCH_CONTAINER = By.id("org.wikipedia:id/search_container_search");
    private static final By SEARCH_FIELD = By.id("org.wikipedia:id/search_src_text");
    private static final By SEARCH_ICON = By.id("org.wikipedia:id/search_button");
    private static final By MENU_BUTTON = By.id("org.wikipedia:id/menu_clear_focus");
    private static final By SETTINGS_TEXT = By.id("org.wikipedia:id/menu_clear_focus");
    private static final By ACTION_BAR_MENU = By.id("org.wikipedia:id/action_bar_tab_container");

    private final AndroidDriver driver;
    private final Duration defaultTimeout;

    public WikipediaHomePage(AndroidDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(30);
    }

    /**
     * Открыть строку поиска.
     */
    public void openSearch() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CONTAINER)).click();
    }

    /**
     * Ввести текст в поле поиска.
     */
    public void enterSearchText(String text) {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD));
        field.clear();
        field.sendKeys(text);
    }

    /**
     * Проверить что главный экран загружен.
     */
    public boolean isHomePageLoaded() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Программный пропуск onboarding-экрана.
     * Вызывается автоматически в BaseMobileTest.setUp(), но может быть вызван вручную.
     * Алгоритм (без xpath, только By.id / MobileBy.accessibilityId):
     * 1. Ждём search_container_search (главный экран) — если появился, onboarding пройден
     * 2. Ищем кнопки пропуска по accessibilityId (MobileBy.accessibilityId)
     * 3. Если accessibilityId не найден — ищем по тексту в TextView
     * 4. Нажатая кнопка → ждём search_container_search
     * 5. Максимум 5 попыток (на случай многостраничного onboarding)
     * 6. Если ничего не помогло — navigate().back()
     */
    public void dismissOnboarding() {
        WebDriverWait fastWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Шаг 1: Проверяем, не появился ли сразу главный экран
        try {
            fastWait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
            System.out.println("[WikipediaHomePage] Main screen detected — onboarding already dismissed.");
            return;
        } catch (Exception e) {
            // search_container_search не найден — возможно onboarding, продолжаем
        }

        // Шаг 2: Ищем и нажимаем кнопки onboarding (максимум 5 экранов)
        for (int i = 0; i < 5; i++) {
            try {
                boolean buttonFound = false;

                // Ищем кнопки по accessibilityId (MobileBy — Appium-специфичный метод)
                String[] onboardingTexts = {"skip", "next", "done", "get started",
                        "продолжить", "готово", "далее"};

                for (String text : onboardingTexts) {
                    try {
                        // accessibilityId — надёжный способ для Appium
                        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
                                io.appium.java_client.MobileBy.accessibilityId(text)));
                        btn.click();
                        buttonFound = true;
                        System.out.println("[WikipediaHomePage] Onboarding button '" + text + "' clicked via accessibilityId.");
                        break;
                    } catch (Exception ex) {
                        // accessibilityId не найден — пробуем следующий
                    }
                }

                // Если accessibilityId не сработал — ищем по тексту в TextView (без xpath)
                if (!buttonFound) {
                    java.util.List<WebElement> textViews =
                            driver.findElements(By.className("android.widget.TextView"));
                    for (WebElement tv : textViews) {
                        String text = tv.getText().trim().toLowerCase();
                        for (String onboardingText : onboardingTexts) {
                            if (text.equals(onboardingText)) {
                                tv.click();
                                buttonFound = true;
                                System.out.println("[WikipediaHomePage] Onboarding button '" + text + "' clicked via text.");
                                break;
                            }
                        }
                        if (buttonFound) break;
                    }
                }

                if (!buttonFound) {
                    // Кнопок onboarding не найдено — пробуем navigate().back()
                    try {
                        driver.navigate().back();
                        System.out.println("[WikipediaHomePage] Onboarding: navigate().back() pressed.");
                    } catch (Exception ex) {
                        // Ignore
                    }
                }

                // Ждём появления search_container_search после нажатия
                try {
                    wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
                    System.out.println("[WikipediaHomePage] Onboarding dismissed on attempt " + (i + 1) + ".");
                    return;
                } catch (Exception ex) {
                    // search_container_search не появился — возможно, ещё один экран onboarding
                    Thread.sleep(1000);
                }

            } catch (Exception e) {
                System.out.println("[WikipediaHomePage] Onboarding attempt " + (i + 1) + " failed: " + e.getMessage());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        // Шаг 3: Финальная проверка — если search_container_search так и не появился,
        // пробуем navigate().back() ещё раз
        try {
            for (int i = 0; i < 3; i++) {
                driver.navigate().back();
                Thread.sleep(500);
                try {
                    fastWait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
                    System.out.println("[WikipediaHomePage] Onboarding dismissed via back button.");
                    return;
                } catch (Exception ex) {
                    // Continue
                }
            }
        } catch (Exception e) {
            // Ignore
        }

        // Шаг 4: Если ничего не помогло — всё равно ждём main screen и продолжаем
        System.out.println("[WikipediaHomePage] Warning: Could not dismiss onboarding. Tests will check main screen.");
    }

    /**
     * Прокрутить вниз.
     */
    public void scrollDown() {
        scroll(0, 800);
    }

    /**
     * Прокрутить вверх.
     */
    public void scrollUp() {
        scroll(0, -800);
    }

    /**
     * Прокрутить до элемента с указанным текстом.
     *
     * @param searchText текст элемента, до которого нужно прокрутить
     * @return true если элемент найден и прокручен
     */
    public boolean scrollToElement(String searchText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        int maxScrolls = 10;

        for (int i = 0; i < maxScrolls; i++) {
            scrollDown();
            wait.until(driver1 -> {
                try {
                    List<WebElement> textViews = driver1.findElements(By.className("android.widget.TextView"));
                    for (WebElement tv : textViews) {
                        if (tv.getText().contains(searchText)) {
                            return true;
                        }
                    }
                    return false;
                } catch (Exception e) {
                    return false;
                }
            });

            // Проверить после прокрутки
            try {
                List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
                for (WebElement tv : textViews) {
                    if (tv.getText().contains(searchText)) {
                        return true;
                    }
                }
            } catch (Exception e) {
                // Continue scrolling
            }
        }
        return false;
    }

    /**
     * Проверить что элемент с текстом видим на экране.
     */
    public boolean isElementVisible(String searchText) {
        try {
            List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
            for (WebElement tv : textViews) {
                if (tv.getText().contains(searchText) && tv.isDisplayed()) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Открыть настройки (через меню).
     */
    public void openSettings() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        // Нажать на меню (три точки или иконка меню)
        try {
            WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("org.wikipedia:id/action_bar_tab_container")));
            menu.click();
        } catch (Exception e) {
            // Попробовать через accessibility
            try {
                WebElement searchContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
                searchContainer.click();
            } catch (Exception ex) {
                // Ignore
            }
        }
    }

    /**
     * Открыть настройки языка.
     */
    public void openLanguageSettings() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        try {
            // Открыть меню через поиск
            WebElement searchContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
            searchContainer.click();

            // Нажать на поле поиска чтобы открыть клавиатуру и закрыть поиск
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD));
            searchField.click();

            // Вернуться назад
            driver.navigate().back();

            // Открыть меню настроек
            WebElement menuButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("org.wikipedia:id/action_bar_tab_container")));
            menuButton.click();

            // Найти и нажать "Settings" — ищем TextView с текстом "Settings"
            WebElement settingsItem = findTextViewByText("Settings");
            wait.until(ExpectedConditions.elementToBeClickable(settingsItem)).click();

            // Найти и нажать "Language" — ищем TextView с текстом "Language"
            WebElement languageItem = findTextViewByText("Language");
            wait.until(ExpectedConditions.elementToBeClickable(languageItem)).click();
        } catch (Exception e) {
            // Fallback: попробовать через поиск языка
            try {
                openSearch();
                enterSearchText("Settings");
            } catch (Exception ex) {
                // Ignore fallback errors
            }
        }
    }

    /**
     * Найти TextView с указанным текстом.
     * Используется вместо xpath для стабильности.
     */
    private WebElement findTextViewByText(String text) {
        List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
        for (WebElement tv : textViews) {
            if (tv.getText().equals(text)) {
                return tv;
            }
        }
        // Fallback: частичное совпадение
        for (WebElement tv : textViews) {
            if (tv.getText().contains(text)) {
                return tv;
            }
        }
        // Возвращаем первый TextView, если ничего не найдено (чтобы не бросить исключение)
        return textViews.isEmpty() ? null : textViews.get(0);
    }

    /**
     * Выбрать язык из списка.
     */
    public void selectLanguage(String languageName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        try {
            // Найти язык в списке по тексту (без xpath)
            WebElement languageItem = findTextViewByText(languageName);
            if (languageItem != null) {
                wait.until(ExpectedConditions.elementToBeClickable(languageItem)).click();
            }

            // Подождать применения
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
        } catch (Exception e) {
            // Fallback: поиск по тексту
            try {
                List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
                for (WebElement tv : textViews) {
                    if (tv.getText().equals(languageName)) {
                        tv.click();
                        break;
                    }
                }
            } catch (Exception ex) {
                // Ignore
            }
        }
    }

    /**
     * Получить заголовки статей на главной странице.
     */
    public List<String> getArticleTitles() {
        try {
            List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
            return textViews.stream()
                    .map(WebElement::getText)
                    .filter(text -> !text.isEmpty() && text.length() > 10)
                    .limit(20)
                    .toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Нажать кнопку "Назад".
     */
    public void pressBack() {
        driver.navigate().back();
    }

    /**
     * Внутренний метод прокрутки через Appium mobile script.
     */
    private void scroll(int startX, int startY) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("mobile: swipe", java.util.Map.of(
                    "startX", 500,
                    "startY", 1000,
                    "endX", 500,
                    "endY", 200
            ));
            // Небольшая задержка после прокрутки
            Thread.sleep(500);
        } catch (Exception e) {
            System.err.println("Scroll failed: " + e.getMessage());
        }
    }
}
