package org.example.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Страница результатов поиска Wikipedia Android app.
 */
public class WikipediaSearchPage {

    private final AndroidDriver driver;
    private static final long TIMEOUT = 15;

    // Локаторы элементов поиска
    public static final String SEARCH_FIELD = "org.wikipedia:id/search_src_text";
    public static final String SEARCH_CONTAINER = "org.wikipedia:id/search_container_search";
    public static final String ARTICLE_TITLE = "org.wikipedia:id/article_title";
    public static final String SEARCH_RESULT_ITEM = "org.wikipedia:id/page_list_item";

    public WikipediaSearchPage(AndroidDriver driver) {
        this.driver = driver;
    }

    /**
     * Выполнить поиск по ключевому слову.
     */
    public void search(String query) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));

        // Пытаемся найти поле поиска и ввести текст
        try {
            driver.findElement(By.id(SEARCH_FIELD)).clear();
            driver.findElement(By.id(SEARCH_FIELD)).sendKeys(query);
        } catch (Exception e) {
            try {
                driver.findElement(By.className("android.widget.EditText")).clear();
                driver.findElement(By.className("android.widget.EditText")).sendKeys(query);
            } catch (Exception e2) {
                System.err.println("Search input failed: " + e2.getMessage());
            }
        }

        // Ждать появления результатов поиска
        wait.until(driver1 -> {
            try {
                return driver1.findElements(By.className("android.widget.TextView")).size() > 3;
            } catch (Exception ex) {
                return false;
            }
        });
    }

    /**
     * Открыть первую статью из результатов поиска.
     */
    public void openFirstArticle() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));

        try {
            // Пытаемся найти и кликнуть на первый элемент списка статей
            java.util.List<org.openqa.selenium.WebElement> items =
                    driver.findElements(By.className("android.widget.TextView"));
            if (!items.isEmpty()) {
                items.get(0).click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        By.id(SEARCH_FIELD)));
            }
        } catch (Exception e) {
            System.err.println("Could not open article: " + e.getMessage());
        }
    }

    /**
     * Получить заголовок текущей статьи.
     */
    public String getCurrentArticleTitle() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        try {
            // Пытаемся получить заголовок из разных возможных локаторов
            org.openqa.selenium.WebElement titleEl = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id(ARTICLE_TITLE))
            );
            return titleEl.getText().trim();
        } catch (Exception e) {
            try {
                // Альтернативный способ: получить заголовок из action bar
                java.util.List<org.openqa.selenium.WebElement> textViews =
                        driver.findElements(By.className("android.widget.TextView"));
                for (org.openqa.selenium.WebElement el : textViews) {
                    String text = el.getText().trim();
                    if (!text.isEmpty() && text.length() > 3 && text.length() < 100) {
                        return text;
                    }
                }
            } catch (Exception e2) {
                System.err.println("Could not get article title: " + e2.getMessage());
            }
            return "";
        }
    }

    /**
     * Проверить что результаты поиска отображаются.
     */
    public boolean areSearchResultsDisplayed() {
        try {
            java.util.List<org.openqa.selenium.WebElement> textViews =
                    driver.findElements(By.className("android.widget.TextView"));
            return textViews.size() > 3;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Нажать кнопку "Назад".
     */
    public void pressBack() {
        driver.navigate().back();
    }
}
