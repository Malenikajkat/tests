package org.example.pages.web;

import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object для страницы автора на quotes.toscrape.com.
 */
public class AuthorPage {

    private static final String BASE_URL = "https://quotes.toscrape.com/";

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов — константы класса для корректного выделения локаторов
    private static final By AUTHOR_TITLE = By.cssSelector(".author-title");
    private static final By AUTHOR_BIRTHDAY = By.cssSelector(".author-birthday");
    private static final By AUTHOR_DESCRIPTION = By.cssSelector(".author-description");
    private static final By AUTHOR_QUOTE = By.cssSelector(".quote");
    private static final By AUTHOR_LINK = By.cssSelector("a[href*=\"/author/\"]");

    @FindBy(css = ".author-title")
    private WebElement authorName;

    @FindBy(css = ".author-birthday")
    private WebElement authorBirthday;

    @FindBy(css = ".author-description")
    private WebElement authorDescription;

    @FindBy(css = ".quote")
    private List<WebElement> authorQuotes;

    public AuthorPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Перейти на страницу автора по клику на ссылку автора на текущей странице.
     * URL извлекается из ссылки на странице, что гарантирует корректность.
     */
    public AuthorPage goToAuthor(String authorName) {
        // На главной: a.author[href*='/author/'] — ссылка автора содержит имя в тексте
        By authorLinkLocator = By.cssSelector("a.author[href*='/author/']");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> authorLinks = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(authorLinkLocator));

        WebElement targetLink = null;
        for (WebElement link : authorLinks) {
            if (link.getText().contains(authorName)) {
                targetLink = link;
                break;
            }
        }
        if (targetLink == null) {
            throw new RuntimeException("Author not found: " + authorName);
        }
        String authorUrl = targetLink.getAttribute("href");
        if (authorUrl != null && !authorUrl.isEmpty()) {
            driver.get(authorUrl);
        } else {
            targetLink.click();
        }
        waitUtils.waitForPageLoaded();
        waitUtils.waitForElementVisible(AUTHOR_TITLE);
        return this;
    }

    /**
     * Перейти на страницу автора напрямую по URL (fallback).
     */
    public AuthorPage goToAuthorByUrl(String authorSlug) {
        String authorUrl = BASE_URL + "author/" + authorSlug;
        driver.get(authorUrl);
        waitUtils.waitForPageLoaded();
        waitUtils.waitForElementVisible(AUTHOR_TITLE);
        return this;
    }

    /**
     * Получить имя автора.
     */
    public String getAuthorName() {
        waitUtils.waitForElementVisible(AUTHOR_TITLE);
        return authorName.getText();
    }

    /**
     * Получить описание автора.
     */
    public String getAuthorDescription() {
        waitUtils.waitForElementVisible(AUTHOR_DESCRIPTION);
        return authorDescription.getText();
    }

    /**
     * Получить количество цитат автора на странице.
     */
    public int getQuotesCount() {
        return authorQuotes.size();
    }

    /**
     * Проверить, что страница автора загружена.
     */
    public boolean isAuthorPageLoaded() {
        return driver.getCurrentUrl().contains("/author/");
    }
}
