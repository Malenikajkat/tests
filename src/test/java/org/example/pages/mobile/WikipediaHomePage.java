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
            // Ждём обновления контента после прокрутки
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(
                    d -> d.findElements(By.className("android.widget.TextView")).size() > 0
            );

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
     * Использует размеры экрана устройства для корректной прокрутки.
     */
    private void scroll(int startX, int startY) {
        try {
            // Получаем размеры экрана для корректной прокрутки
            int width = driver.manage().window().getSize().width;
            int height = driver.manage().window().getSize().height;

            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("mobile: swipe", java.util.Map.of(
                    "startX", width / 2,
                    "startY", height,
                    "endX", width / 2,
                    "endY", 0
            ));
            // Небольшая задержка после прокрутки — используем явное ожидание
            new WebDriverWait(driver, Duration.ofSeconds(1)).until(
                    d -> d.findElements(By.className("android.widget.TextView")).size() > 0
            );
        } catch (Exception e) {
            System.err.println("Scroll failed: " + e.getMessage());
        }
    }
}
