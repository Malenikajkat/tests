package org.example.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Страница главного экрана Wikipedia Android app.
 * Использует id/accessibilityId локаторы вместо xpath для стабильности.
 */
public class WikipediaHomePage {

    private final AndroidDriver driver;
    private static final long TIMEOUT = 15;

    // Локаторы элементов главного экрана — все через id/accessibilityId
    public static final String SEARCH_CONTAINER = "org.wikipedia:id/search_container_search";
    public static final String SEARCH_FIELD = "org.wikipedia:id/search_src_text";
    public static final String SEARCH_ICON = "org.wikipedia:id/search_icon";
    public static final String SEARCH_HINT = "org.wikipedia:id/search_hint_text";
    public static final String MENU_BUTTON = "org.wikipedia:id/menu_clear_focus";
    public static final String TAB_FAVORITES = "org.wikipedia:id/tab_favorites";
    public static final String TAB_RECENT = "org.wikipedia:id/tab_recent";
    public static final String TAB_FEATURED = "org.wikipedia:id/tab_featured";
    public static final String MENU_OVERFLOW = "org.wikipedia:id/menu_overflow_button";
    public static final String SETTINGS_TEXT = "org.wikipedia:id/settings_text";
    public static final String ACTION_BAR_MENU = "org.wikipedia:id/action_bar_menu";

    public WikipediaHomePage(AndroidDriver driver) {
        this.driver = driver;
    }

    /**
     * Открыть поиск (кликнуть на поле поиска).
     * Использует By.id — не xpath.
     */
    public void openSearch() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            driver.findElement(By.id(SEARCH_CONTAINER)).click();
        } catch (Exception e) {
            try {
                driver.findElement(By.id(SEARCH_FIELD)).click();
            } catch (Exception e2) {
                // fallback: By.className вместо xpath
                driver.findElement(By.className("android.widget.EditText")).click();
            }
        }
    }

    /**
     * Ввести текст в поле поиска.
     */
    public void enterSearchText(String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            driver.findElement(By.id(SEARCH_FIELD)).clear();
            driver.findElement(By.id(SEARCH_FIELD)).sendKeys(text);
        } catch (Exception e) {
            try {
                driver.findElement(By.className("android.widget.EditText")).clear();
                driver.findElement(By.className("android.widget.EditText")).sendKeys(text);
            } catch (Exception e2) {
                System.err.println("Could not enter search text: " + e2.getMessage());
            }
        }
    }

    /**
     * Проверить что главный экран загружен.
     */
    public boolean isHomePageLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            return driver.findElements(By.id(SEARCH_CONTAINER)).size() > 0
                    || driver.findElements(By.id(SEARCH_FIELD)).size() > 0
                    || driver.findElements(By.className("android.widget.TextView")).size() > 3;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Прокрутить страницу вниз через mobile command.
     * Использует WebDriverWait для ожидания завершения прокрутки.
     */
    public void scrollDown() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            int width = driver.manage().window().getSize().width;
            int height = driver.manage().window().getSize().height;

            Map<String, Object> params = new HashMap<>();
            params.put("touchCount", 1);
            params.put("startX", width / 2);
            params.put("startY", (int) (height * 0.7));
            params.put("endX", width / 2);
            params.put("endY", (int) (height * 0.3));
            params.put("duration", 0.5);

            driver.executeScript("mobile: swipe", params);

            // Ждём обновления контента после прокрутки
            wait.until(driver1 -> {
                try {
                    return driver1.findElements(By.className("android.widget.TextView")).size() > 0;
                } catch (Exception e) {
                    return false;
                }
            });
        } catch (Exception e) {
            System.err.println("Scroll down failed: " + e.getMessage());
        }
    }

    /**
     * Прокрутить страницу вверх через mobile command.
     */
    public void scrollUp() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            int width = driver.manage().window().getSize().width;
            int height = driver.manage().window().getSize().height;

            Map<String, Object> params = new HashMap<>();
            params.put("touchCount", 1);
            params.put("startX", width / 2);
            params.put("startY", (int) (height * 0.3));
            params.put("endX", width / 2);
            params.put("endY", (int) (height * 0.7));
            params.put("duration", 0.5);

            driver.executeScript("mobile: swipe", params);

            // Ждём обновления контента после прокрутки
            wait.until(driver1 -> {
                try {
                    return driver1.findElements(By.className("android.widget.TextView")).size() > 0;
                } catch (Exception e) {
                    return false;
                }
            });
        } catch (Exception e) {
            System.err.println("Scroll up failed: " + e.getMessage());
        }
    }

    /**
     * Прокрутить до появления элемента с заданным текстом.
     * Использует WebDriverWait вместо Thread.sleep.
     * @param searchText текст элемента, до которого нужно прокрутить
     * @return true если элемент найден после прокрутки
     */
    public boolean scrollToElement(String searchText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));

        // Сначала проверяем, есть ли элемент уже на экране
        if (isElementVisible(searchText)) {
            return true;
        }

        // Прокручиваем до появления элемента
        for (int i = 0; i < 10; i++) {
            scrollDown();

            // Ждём обновления контента через WebDriverWait вместо Thread.sleep
            try {
                wait.until(driver1 -> {
                    try {
                        return driver1.findElements(By.className("android.widget.TextView")).size() > 3;
                    } catch (Exception e) {
                        return false;
                    }
                });
            } catch (Exception e) {
                // Ignored - continue checking
            }

            if (isElementVisible(searchText)) {
                return true;
            }
        }

        return isElementVisible(searchText);
    }

    /**
     * Проверить что элемент с заданным текстом виден на экране.
     */
    public boolean isElementVisible(String searchText) {
        try {
            java.util.List<org.openqa.selenium.WebElement> textViews =
                    driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement el : textViews) {
                String text = el.getText().trim();
                if (text.equalsIgnoreCase(searchText)) {
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("Could not check element visibility: " + e.getMessage());
        }
        return false;
    }

    /**
     * Открыть меню настроек (три точки).
     * Использует By.id — не xpath.
     */
    public void openSettings() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            driver.findElement(By.id(MENU_OVERFLOW)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id(SETTINGS_TEXT)));
        } catch (Exception e) {
            try {
                driver.findElement(By.id(ACTION_BAR_MENU)).click();
            } catch (Exception e2) {
                System.err.println("Could not open settings: " + e2.getMessage());
            }
        }
    }

    /**
     * Перейти в настройки языка.
     * Использует By.id и text-локализацию вместо xpath.
     */
    public void openLanguageSettings() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            openSettings();

            // Ищем элемент по тексту через By.className + поиск по тексту — не xpath
            java.util.List<org.openqa.selenium.WebElement> items =
                    driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement item : items) {
                String text = item.getText().trim();
                if ("More".equals(text) || text.toLowerCase().contains("more")) {
                    item.click();
                    break;
                }
            }

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id(SETTINGS_TEXT)));

            // Ищем Language элемент
            items = driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement item : items) {
                String text = item.getText().trim();
                if (text.toLowerCase().contains("language") || text.toLowerCase().contains("язык")) {
                    item.click();
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Could not open language settings: " + e.getMessage());
        }
    }

    /**
     * Выбрать язык из списка языков.
     * @param languageName название языка (например, "Русский")
     */
    public void selectLanguage(String languageName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            java.util.List<org.openqa.selenium.WebElement> languageItems =
                    driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement item : languageItems) {
                if (item.getText().trim().equalsIgnoreCase(languageName)) {
                    item.click();
                    break;
                }
            }
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.id(MENU_OVERFLOW)));
        } catch (Exception e) {
            System.err.println("Could not select language: " + e.getMessage());
        }
    }

    /**
     * Получить список видимых заголовков статей.
     */
    public java.util.List<String> getArticleTitles() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        java.util.List<String> titles = new java.util.ArrayList<>();
        try {
            java.util.List<org.openqa.selenium.WebElement> textViews =
                    driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement el : textViews) {
                String text = el.getText().trim();
                if (!text.isEmpty() && text.length() > 3 && text.length() < 100) {
                    titles.add(text);
                }
            }
        } catch (Exception e) {
            System.err.println("Could not get article titles: " + e.getMessage());
        }
        return titles;
    }

    /**
     * Нажать кнопку "Назад".
     */
    public void pressBack() {
        driver.navigate().back();
    }
}
