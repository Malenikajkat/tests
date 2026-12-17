package org.example.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object для экрана поиска Wikipedia Android.
 * Содержит методы поиска и навигации по статьям.
 */
public class WikipediaSearchPage {

    // Локаторы элементов
    private static final By SEARCH_FIELD = By.id("org.wikipedia:id/search_src_text");
    private static final By SEARCH_CONTAINER = By.id("org.wikipedia:id/search_container_search");
    private static final By ARTICLE_TITLE = By.id("org.wikipedia:id/page_title_text");
    private static final By SEARCH_RESULT_ITEM = By.className("android.widget.TextView");

    private final AndroidDriver driver;
    private final Duration defaultTimeout;

    public WikipediaSearchPage(AndroidDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(30);
    }

    /**
     * Выполнить поиск по ключевому слову.
     */
    public void search(String query) {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        WikipediaHomePage homePage = new WikipediaHomePage(driver);
        homePage.openSearch();
        homePage.enterSearchText(query);

        // Нажать Enter или поиск
        try {
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD));
            searchField.submit();
        } catch (Exception e) {
            // Попробовать нажать кнопку поиска
            try {
                WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(
                        By.id("org.wikipedia:id/search_button")));
                searchButton.click();
            } catch (Exception ex) {
                // Ignore
            }
        }
    }

    /**
     * Открыть первую статью из результатов поиска.
     */
    public void openFirstArticle() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        try {
            // Ждать появления результатов поиска
            wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE));

            // Нажать на первый результат
            List<WebElement> results = driver.findElements(By.className("android.widget.TextView"));
            for (WebElement result : results) {
                String text = result.getText().trim();
                if (!text.isEmpty() && text.length() > 20 && !text.contains("Wikipedia")) {
                    result.click();
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Could not open first article: " + e.getMessage());
        }
    }

    /**
     * Получить текущий заголовок статьи.
     */
    public String getCurrentArticleTitle() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement titleElement = wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE));
            return titleElement.getText().trim();
        } catch (Exception e) {
            // Fallback: получить заголовок из action bar
            try {
                WebElement actionBarTitle = driver.findElement(
                        By.id("org.wikipedia:id/action_bar_title"));
                return actionBarTitle.getText().trim();
            } catch (Exception ex) {
                return "";
            }
        }
    }

    /**
     * Проверить что результаты поиска отображаются.
     */
    public boolean areSearchResultsDisplayed() {
        try {
            List<WebElement> results = driver.findElements(By.className("android.widget.TextView"));
            return results.size() > 2;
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
