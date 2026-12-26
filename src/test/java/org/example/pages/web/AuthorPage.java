package org.example.pages.web;

import org.example.utils.ConfigLoader;
import org.example.utils.TestUtils;
import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object для страницы автора на quotes.toscrape.com.
 * Содержит локаторы и методы для взаимодействия со страницей автора.
 */
public class AuthorPage {

    private static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthorPage.class);

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов — константы класса для корректного выделения локаторов
    private static final By AUTHOR_TITLE = By.cssSelector("h3");
    private static final By AUTHOR_BIRTHDAY = By.cssSelector(".author-birthday");
    private static final By AUTHOR_DESCRIPTION = By.cssSelector("div.col-md-8 p:not(.author-tags p)");
    private static final By AUTHOR_QUOTE = By.cssSelector(".quote");
    // Fallback: любой заголовок h1 (авторская страница содержит h1 с именем автора)
    private static final By AUTHOR_PAGE_HEADER = By.cssSelector("h1");

    public AuthorPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    /**
     * Перейти на страницу автора по имени.
     * Конструирует URL напрямую через slug.
     *
     * @param authorName имя автора (например, "Albert Einstein")
     * @return this для fluent API
     */
    public AuthorPage goToAuthor(String authorName) {
        String slug = TestUtils.slugOf(authorName);
        String authorUrl = BASE_URL + "/author/" + slug + "/";
        driver.get(authorUrl);
        waitUtils.waitForPageLoaded();
        // Ждём заголовок автора или h1 как fallback
        try {
            waitUtils.waitForElementVisible(AUTHOR_TITLE);
        } catch (Exception e) {
            log.warn("Author title (h3) not found, trying h1 fallback: {}", e.getMessage());
            waitUtils.waitForElementVisible(AUTHOR_PAGE_HEADER);
        }
        return this;
    }

    /**
     * Получить имя автора из h3-заголовка на странице автора.
     */
    public String getAuthorName() {
        try {
            waitUtils.waitForElementVisible(AUTHOR_TITLE);
            return driver.findElement(AUTHOR_TITLE).getText().trim();
        } catch (Exception e) {
            log.warn("[AuthorPage] Could not get author name from h3: {}, trying h1", e.getMessage());
            try {
                return driver.findElement(AUTHOR_PAGE_HEADER).getText().trim();
            } catch (Exception ex) {
                log.warn("[AuthorPage] Could not get author name from h1 either");
                return "";
            }
        }
    }

    /**
     * Получить описание автора (Born + Description).
     */
    public String getAuthorDescription() {
        try {
            List<WebElement> paragraphs = driver.findElements(By.tagName("p"));
            StringBuilder description = new StringBuilder();
            for (WebElement p : paragraphs) {
                String text = p.getText().trim();
                if (!text.isEmpty() && (text.startsWith("Born:") || text.contains(":"))) {
                    if (description.length() > 0) {
                        description.append(" ");
                    }
                    description.append(text);
                }
            }
            return description.toString().replaceAll("\\s+", " ").trim();
        } catch (Exception e) {
            log.error("[AuthorPage] getAuthorDescription error: {}", e.getMessage());
        }
        return "";
    }

    /**
     * Получить количество цитат автора на странице.
     */
    public int getQuotesCount() {
        waitUtils.waitForElementVisible(AUTHOR_QUOTE);
        return driver.findElements(AUTHOR_QUOTE).size();
    }

    /**
     * Проверить, что страница автора загружена.
     */
    public boolean isAuthorPageLoaded() {
        return driver.getCurrentUrl().contains("/author/");
    }

    /**
     * Получить текущий URL страницы автора.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
