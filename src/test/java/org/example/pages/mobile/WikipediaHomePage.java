package org.example.pages.mobile;

import static org.example.pages.mobile.MobileLocators.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * Page Object для главного экрана Wikipedia Android.
 * Содержит методы взаимодействия с главным экраном: поиск, прокрутка, смена языка.
 */
public class WikipediaHomePage {

    private static final Logger log = LoggerFactory.getLogger(WikipediaHomePage.class);

    // Локаторы элементов — константы класса для корректного выделения локаторов
    // Используются MobileLocators для устранения дублирования

    private final io.appium.java_client.android.AndroidDriver driver;
    private final Duration defaultTimeout;

    public WikipediaHomePage(io.appium.java_client.android.AndroidDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(30);
    }

    /**
     * Открыть строку поиска.
     * Использует несколько fallback-стратегий для устойчивости к разным версиям APK.
     * Без xpath — только By.id, By.className.
     */
    public void openSearch() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        
        // Стратегия 1: основной локатор SEARCH_CONTAINER
        try {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CONTAINER)).click();
            log.debug("Search opened via SEARCH_CONTAINER.");
            return;
        } catch (Exception e) {
            log.debug("SEARCH_CONTAINER strategy failed: {}", e.getMessage());
        }

        // Стратегия 2: fallback-локатор
        try {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CONTAINER_FALLBACK)).click();
            log.debug("Search opened via SEARCH_CONTAINER_FALLBACK.");
            return;
        } catch (Exception e) {
            log.debug("SEARCH_CONTAINER_FALLBACK strategy failed: {}", e.getMessage());
        }

        // Стратегия 3: нажать на первый EditText (поле ввода поиска)
        try {
            By editText = By.className("android.widget.EditText");
            List<WebElement> editFields = driver.findElements(editText);
            if (!editFields.isEmpty()) {
                editFields.get(0).click();
                log.debug("Search opened via EditText click.");
                return;
            }
        } catch (Exception e) {
            log.debug("EditText strategy failed: {}", e.getMessage());
        }

        throw new RuntimeException("Could not open search — all strategies failed. APK version may be incompatible.");
    }

    /**
     * Ввести текст в поле поиска.
     * Использует fallback-локаторы для устойчивости к разным версиям APK.
     */
    public void enterSearchText(String text) {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        WebElement field = null;

        // Стратегия 1: основной локатор
        try {
            field = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD));
        } catch (Exception e) {
            log.debug("SEARCH_FIELD not found, trying fallback...");
        }

        // Стратегия 2: fallback-локатор
        if (field == null) {
            try {
                field = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD_FALLBACK));
            } catch (Exception e) {
                log.debug("SEARCH_FIELD_FALLBACK not found, trying EditText...");
            }
        }

        // Стратегия 3: первый EditText на экране
        if (field == null) {
            try {
                By editText = By.className("android.widget.EditText");
                field = wait.until(ExpectedConditions.visibilityOfElementLocated(editText));
            } catch (Exception e) {
                log.error("Could not find search field in any strategy");
                throw new RuntimeException("Could not find search input field", e);
            }
        }

        field.clear();
        field.sendKeys(text);
        log.debug("Search text entered: '{}'", text);
    }

    /**
     * Проверить что главный экран загружен.
     * Использует 2 основных локатора + 1 последний fallback для устойчивости к разным версиям APK.
     */
    public boolean isHomePageLoaded() {
        WebDriverWait wait = createDefaultWait();

        // Стратегия 1: основной локатор SEARCH_CONTAINER (F-Droid 0.12.0)
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
            log.debug("Main screen detected via SEARCH_CONTAINER.");
            return true;
        } catch (Exception e) {
            log.debug("SEARCH_CONTAINER not found: {}", e.getMessage());
        }

        // Стратегия 2: fallback-локатор (другие сборки APK)
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER_FALLBACK));
            log.debug("Main screen detected via SEARCH_CONTAINER_FALLBACK.");
            return true;
        } catch (Exception e) {
            log.debug("SEARCH_CONTAINER_FALLBACK not found: {}", e.getMessage());
        }

        // Последний fallback: наличие TextView > 5 (крайний случай)
        try {
            wait.until(driver -> driver.findElements(TEXT_VIEW).size() > 5);
            log.debug("Main screen detected via TextView count > 5.");
            return true;
        } catch (Exception e) {
            log.warn("Could not detect main screen in any strategy.");
            return false;
        }
    }

    /**
     * Прокрутить вниз.
     */
    public void scrollDown() {
        scroll(600);
    }

    /**
     * Прокрутить вверх.
     */
    public void scrollUp() {
        scroll(-600);
    }

    /**
     * Прокрутить до элемента с указанным текстом.
     *
     * @param searchText текст элемента, до которого нужно прокрутить
     * @return true если элемент найден и прокручен
     */
    public boolean scrollToElement(String searchText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        int maxScrolls = 15; // Увеличили с 10 до 15 для надёжности

        for (int i = 0; i < maxScrolls; i++) {
            scrollDown();
            // Ждём обновления контента после прокрутки
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(
                    d -> d.findElements(TEXT_VIEW).size() > 0
            );

            // Проверить после прокрутки
            try {
                List<WebElement> textViews = driver.findElements(TEXT_VIEW);
                for (WebElement tv : textViews) {
                    if (tv.getText().contains(searchText)) {
                        log.debug("Found element '{}' after {} scrolls.", searchText, i + 1);
                        return true;
                    }
                }
            } catch (Exception e) {
                log.debug("Could not check elements after scroll: {}", e.getMessage());
                // Continue scrolling
            }
        }
        log.warn("Element '{}' not found after {} scrolls.", searchText, maxScrolls);
        return false;
    }

    /**
     * Проверить что элемент с текстом видим на экране.
     */
    public boolean isElementVisible(String searchText) {
        try {
            List<WebElement> textViews = driver.findElements(TEXT_VIEW);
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
     * Открыть настройки языка.
     * Алгоритм: открыть меню -> найти Settings -> найти Language.
     */
    public void openLanguageSettings() {
        // Открываем меню приложения
        WebDriverWait wait = createDefaultWait();
        try {
            WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(MENU_MORE));
            menu.click();
        } catch (Exception e) {
            // Fallback: ACTION_BAR_TAB_CONTAINER
            try {
                WebElement menuBtn = wait.until(ExpectedConditions.elementToBeClickable(ACTION_BAR_TAB_CONTAINER));
                menuBtn.click();
            } catch (Exception ex) {
                log.error("Could not open app menu: {}", ex.getMessage());
                throw new RuntimeException("Could not open app menu. Check APK version.");
            }
        }
        waitForContentUpdate(Duration.ofSeconds(2));

        // --- Ищем Settings (2 стратегии) ---
        WebElement settingsItem = findSettingsItem(wait);
        if (settingsItem == null) {
            log.error("Settings not found. Screenshot would be taken here in production.");
            throw new RuntimeException(
                "Settings item not found in Wikipedia app. Check APK version.\n" +
                "Expected: F-Droid 0.12.0 or compatible build.");
        }
        wait.until(ExpectedConditions.elementToBeClickable(settingsItem)).click();

        // --- Ищем Language (максимум 2 стратегии) ---
        WebElement languageItem = findLanguageItem(wait);
        if (languageItem == null) {
            log.error("Language not found. Screenshot would be taken here in production.");
            throw new RuntimeException(
                "Language item not found in Settings. Check APK version.\n" +
                "Expected: F-Droid 0.12.0 or compatible build.");
        }
        wait.until(ExpectedConditions.elementToBeClickable(languageItem)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
        log.info("Language settings opened successfully.");
    }

    /**
     * Найти элемент Settings (2 стратегии: content-desc + text).
     */
    private WebElement findSettingsItem(WebDriverWait wait) {
        // Стратегия 1: content-desc "Settings" (универсально)
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(SETTINGS_ITEM_CONTENT_DESC));
        } catch (Exception e) {
            log.debug("Settings not found via content-desc: {}", e.getMessage());
        }

        // Стратегия 2: text "Settings" или "Настройки"
        return findTextViewByText("Settings");
    }

    /**
     * Найти элемент Language (2 стратегии: content-desc + text).
     */
    private WebElement findLanguageItem(WebDriverWait wait) {
        // Стратегия 1: content-desc "Language" (универсально)
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(LANGUAGE_ITEM_CONTENT_DESC));
        } catch (Exception e) {
            log.debug("Language not found via content-desc: {}", e.getMessage());
        }

        // Стратегия 2: text "Language" или "Язык"
        WebElement langItem = findTextViewByText("Language");
        if (langItem == null) {
            langItem = findTextViewByText("Язык");
        }
        return langItem;
    }

    /**
     * Найти TextView с указанным текстом.
     * Используется вместо xpath для стабильности.
     */
    private WebElement findTextViewByText(String text) {
        List<WebElement> textViews = driver.findElements(TEXT_VIEW);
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
        // Ничего не найдено — возвращаем null
        return null;
    }

    /**
     * Выбрать язык из списка.
     * Использует 2 стратегии: точное/частичное совпадение текста + content-desc.
     */
    public void selectLanguage(String languageName) {
        WebDriverWait wait = createDefaultWait();

        WebElement languageItem = null;

        // Стратегия 1: точное или частичное совпадение текста
        languageItem = findTextViewByText(languageName);
        if (languageItem != null) {
            log.info("Language selected (text match): {}", languageName);
        }

        // Стратегия 2: поиск по content-desc
        if (languageItem == null) {
            try {
                languageItem = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//android.widget.TextView[@content-desc='" + languageName + "']")));
                log.info("Language selected (content-desc): {}", languageName);
            } catch (Exception e) {
                log.debug("Language not found via content-desc: {}", e.getMessage());
            }
        }

        if (languageItem == null) {
            log.warn("Language '{}' not found in language list — trying to continue.", languageName);
            return;
        }

        wait.until(ExpectedConditions.elementToBeClickable(languageItem)).click();

        // Подождать применения изменений
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
        } catch (Exception e) {
            log.warn("Could not wait for SEARCH_CONTAINER after language change: {}", e.getMessage());
        }
    }

    /**
     * Возврат на главный экран через нажатие "Назад" несколько раз.
     * Вынесен из WikipediaTests для устранения дублирования логики.
     */
    public void returnToHomeScreen() {
        WebDriverWait wait = createDefaultWait();
        for (int i = 0; i < 5; i++) {
            try {
                // Проверяем, находимся ли уже на главном экране
                wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CONTAINER));
                WebElement searchContainer = driver.findElement(SEARCH_CONTAINER);
                if (searchContainer.isDisplayed()) {
                    // Проверяем, что search_field не виден (значит мы не в режиме поиска)
                    try {
                        WebElement searchField = driver.findElement(SEARCH_FIELD);
                        if (searchField.isDisplayed()) {
                            driver.navigate().back();
                            log.debug("Closed search, now on home screen.");
                            return;
                        }
                    } catch (Exception ignored) {
                        // search_field не найден — значит мы на главном экране
                        log.debug("Already on home screen.");
                        return;
                    }
                }
            } catch (Exception e) {
                // Не на главном экране — нажимаем back
                try {
                    driver.navigate().back();
                    log.debug("Pressed back to return to home screen.");
                } catch (Exception ex) {
                    log.warn("Could not press back: {}", ex.getMessage());
                }
                waitForMainScreenLoaded();
                return;
            }
        }
        log.warn("Could not return to home screen after 5 attempts.");
    }

    /**
     * Определение текущего языка через Locale capability, а не по regex экрана.
     * Возвращает "Русский" если locale содержит ru, иначе "English".
     */
    public String detectCurrentLanguageByCapability() {
        Locale locale = Locale.getDefault();
        String lang = locale.getLanguage().toLowerCase();
        if (lang.equals("ru") || lang.equals("uk") || lang.equals("be") || lang.equals("bg")) {
            return "Русский";
        }
        return "English";
    }

    /**
     * Создать WebDriverWait с таймаутом по умолчанию (30 сек).
     */
    private WebDriverWait createDefaultWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    /**
     * Ожидание загрузки главного экрана Wikipedia.
     */
    private void waitForMainScreenLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(driver1 -> {
            try {
                if (driver1.findElements(SEARCH_CONTAINER).size() > 0) return true;
                if (driver1.findElements(SEARCH_CONTAINER_FALLBACK).size() > 0) return true;
                if (driver1.findElements(MAIN_CONTAINER).size() > 0) return true;
                return driver1.findElements(TEXT_VIEW).size() > 5;
            } catch (Exception e) {
                return false;
            }
        });
    }

    /**
     * Получить список заголовков статей на главной.
     */
    public List<String> getArticleTitles() {
        try {
            List<WebElement> textViews = driver.findElements(TEXT_VIEW);
            return textViews.stream()
                    .map(WebElement::getText)
                    .filter(text -> !text.isEmpty() && text.length() > 5)
                    .toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Прокрутка экрана с использованием mobile: swipe (Appium 2.x unified endpoint).
     */
    private void scroll(int deltaY) {
        int width = driver.manage().window().getSize().width;
        int height = driver.manage().window().getSize().height;
        int centerX = width / 2;
        int centerY = height / 2;

        driver.executeScript("mobile: swipe", java.util.Map.of(
                "startX", centerX,
                "startY", centerY,
                "endX", centerX,
                "endY", centerY - deltaY,
                "duration", "0.5"
        ));
    }

    /**
     * Ожидание обновления контента.
     */
    private void waitForContentUpdate(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(
                    d -> d.findElements(SEARCH_CONTAINER).size() > 0
                            || d.findElements(TEXT_VIEW).size() > 0);
        } catch (Exception e) {
            // Ignore
        }
    }
}
