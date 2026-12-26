package org.example.pages.mobile;

import static org.example.pages.mobile.MobileLocators.*;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Page Object для экрана поиска Wikipedia Android.
 * Содержит методы поиска и навигации по статьям.
 */
public class WikipediaSearchPage {

    private static final Logger log = LoggerFactory.getLogger(WikipediaSearchPage.class);

    // Локаторы элементов — константы класса для корректного выделения локаторов
    // Используются MobileLocators для устранения дублирования

    private final io.appium.java_client.android.AndroidDriver driver;
    private final Duration defaultTimeout;

    public WikipediaSearchPage(io.appium.java_client.android.AndroidDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(30);
    }

    /**
     * Создать WebDriverWait с таймаутом по умолчанию.
     */
    private WebDriverWait createDefaultWait() {
        return new WebDriverWait(driver, defaultTimeout);
    }

    /**
     * Выполнить поиск и открыть первую статью.
     * Объединяет search() + openFirstArticle() для устранения дублирования кода.
     * Используется в M2, M4, M6, M8, M9.
     *
     * @param query поисковый запрос
     */
    public void searchAndOpenFirst(String query) {
        search(query);
        openFirstArticle();
        log.info("Search and open first completed for query: {}", query);
    }

    /**
     * Выполнить поиск, открыть первую статью и дождаться загрузки статьи.
     * Объединяет searchAndOpenFirst + ожидание невидимости поля поиска.
     * Устраняет дублирование паттерна: search → open → wait for search field invisible.
     * Используется в M2, M4, M6, M8, M9.
     *
     * @param query поисковый запрос
     * @return WebDriverWait для дальнейших ожиданий
     */
    public WebDriverWait searchAndWaitForArticle(String query) {
        searchAndOpenFirst(query);
        WebDriverWait wait = createDefaultWait();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(SEARCH_FIELD));
        log.info("Article loaded after search for: '{}'", query);
        return wait;
    }

    /**
     * Выполнить поиск по ключевому слову.
     * Использует 3 стратегии отправки: submit() → icon click → KeyEvent ENTER.
     */
    public void search(String query) {
        WebDriverWait wait = createDefaultWait();
        log.info("Searching for: {}", query);

        WikipediaHomePage homePage = new WikipediaHomePage(driver);
        homePage.openSearch();
        homePage.enterSearchText(query);

        // Стратегия 1: submit() на SEARCH_FIELD
        try {
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD));
            searchField.submit();
            log.debug("Search submitted via submit().");
            waitForSearchResultsInternal(wait);
            return;
        } catch (Exception e) {
            log.debug("submit() failed: {}", e.getMessage());
        }

        // Стратегия 2: CLICK на SEARCH_ICON
        try {
            WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_ICON));
            searchButton.click();
            log.debug("Search submitted via SEARCH_ICON click.");
            waitForSearchResultsInternal(wait);
            return;
        } catch (Exception e) {
            log.debug("SEARCH_ICON click failed: {}", e.getMessage());
        }

        // Последний fallback: KeyEvent ENTER на SEARCH_FIELD
        try {
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD));
            searchField.sendKeys("\uE007"); // KeyEvent ENTER
            log.debug("Search submitted via KeyEvent ENTER.");
            waitForSearchResultsInternal(wait);
            return;
        } catch (Exception e) {
            log.debug("KeyEvent ENTER failed: {}", e.getMessage());
        }

        log.warn("Could not submit search for query: '{}'", query);
    }

    /**
     * Ожидать появления результатов поиска.
     * Публичная версия для использования в тестах.
     */
    public void waitForSearchResults(WebDriverWait wait) {
        try {
            wait.until(driver1 -> areSearchResultsDisplayed());
        } catch (Exception e) {
            log.warn("Search results not displayed: {}", e.getMessage());
        }
    }

    /**
     * Ожидать появления результатов поиска (приватная версия).
     */
    private void waitForSearchResultsInternal(WebDriverWait wait) {
        try {
            wait.until(driver1 -> areSearchResultsDisplayed());
        } catch (Exception e) {
            log.warn("Search results not displayed: {}", e.getMessage());
        }
    }

    /**
     * Открыть первую статью из результатов поиска.
     * Использует 2 основных локатора + 1 последний fallback (TextView click).
     */
    public void openFirstArticle() {
        WebDriverWait wait = createDefaultWait();

        // Стратегия 1: ARTICLE_TITLE (F-Droid 0.12.0)
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE));
            WebElement firstResult = wait.until(ExpectedConditions.elementToBeClickable(ARTICLE_TITLE));
            firstResult.click();
            log.debug("Article opened via ARTICLE_TITLE.");
            return;
        } catch (Exception e) {
            log.debug("ARTICLE_TITLE not found: {}", e.getMessage());
        }

        // Стратегия 2: SEARCH_RESULT_TITLE (fallback)
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_RESULT_TITLE));
            WebElement firstResult = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_RESULT_TITLE));
            firstResult.click();
            log.debug("Article opened via SEARCH_RESULT_TITLE.");
            return;
        } catch (Exception e) {
            log.debug("SEARCH_RESULT_TITLE not found: {}", e.getMessage());
        }

        // Последний fallback: первый TextView с текстом > 10 символов
        try {
            wait.until(driver1 -> {
                List<WebElement> textViews = driver1.findElements(TEXT_VIEW);
                return textViews.stream().anyMatch(tv -> {
                    String text = tv.getText().trim();
                    return !text.isEmpty() && text.length() > 10 && tv.isDisplayed();
                });
            });

            List<WebElement> textViews = driver.findElements(TEXT_VIEW);
            for (WebElement tv : textViews) {
                String text = tv.getText().trim();
                if (!text.isEmpty() && text.length() > 10 && tv.isDisplayed()) {
                    tv.click();
                    log.debug("Article opened via TextView: {}", text.substring(0, Math.min(30, text.length())));
                    return;
                }
            }
        } catch (Exception e) {
            log.debug("TextView fallback failed: {}", e.getMessage());
        }

        throw new RuntimeException(
            "Could not open any article from search results — APK version incompatible.\n" +
            "Expected: F-Droid 0.12.0 or compatible build.");
    }

    /**
     * Получить текущий заголовок статьи.
     */
    public String getCurrentArticleTitle() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement titleElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    ARTICLE_TITLE));
            return titleElement.getText().trim();
        } catch (Exception e) {
            // Fallback: получить заголовок из action bar
            try {
                WebElement actionBarTitle = driver.findElement(
                        ACTION_BAR_TITLE);
                return actionBarTitle.getText().trim();
            } catch (Exception ex) {
                return "";
            }
        }
    }

    /**
     * Минимальное количество элементов для считания результатов поиска.
     */
    private static final int MIN_SEARCH_RESULTS = 3;

    /**
     * Проверить что результаты поиска отображаются.
     */
    public boolean areSearchResultsDisplayed() {
        try {
            List<WebElement> results = driver.findElements(TEXT_VIEW);
            return results.size() >= MIN_SEARCH_RESULTS;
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
