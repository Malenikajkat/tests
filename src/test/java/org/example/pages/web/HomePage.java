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
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object для главной страницы quotes.toscrape.com.
 */
public class HomePage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов
    private static final By QUOTE_ELEMENT = By.cssSelector(".quote");
    private static final By QUOTE_TEXT = By.cssSelector(".quote .text");
    private static final By QUOTE_AUTHOR = By.cssSelector(".quote .author");
    private static final By AUTHOR_LINK = By.cssSelector(".quote .author a");
    private static final By TAG_LINK = By.cssSelector(".quote .tags a.tag");
    private static final By NEXT_BUTTON = By.cssSelector(".next a");
    private static final By LOGIN_LINK = By.cssSelector(".col-md-8 a[href='/login']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Получить список всех цитат на странице.
     */
    public List<WebElement> getQuotes() {
        waitUtils.waitForElementVisible(QUOTE_ELEMENT);
        return driver.findElements(QUOTE_ELEMENT);
    }

    /**
     * Получить количество цитат на странице.
     */
    public int getQuotesCount() {
        return getQuotes().size();
    }

    /**
     * Получить текст первой цитаты.
     */
    public String getFirstQuoteText() {
        waitUtils.waitForElementVisible(QUOTE_TEXT);
        List<WebElement> quoteTextElements = driver.findElements(QUOTE_TEXT);
        if (!quoteTextElements.isEmpty()) {
            String text = quoteTextElements.get(0).getText();
            int tagsIndex = text.indexOf("tag(s)");
            if (tagsIndex > 0) {
                text = text.substring(0, tagsIndex);
            }
            return text.replace("\"", "").trim();
        }
        return "";
    }

    /**
     * Получить автора первой цитаты.
     */
    public String getFirstQuoteAuthor() {
        waitUtils.waitForElementVisible(QUOTE_AUTHOR);
        List<WebElement> quoteAuthorElements = driver.findElements(QUOTE_AUTHOR);
        if (!quoteAuthorElements.isEmpty()) {
            String author = quoteAuthorElements.get(0).getText();
            return author.replaceFirst("\\s*About.*$", "").trim();
        }
        return "";
    }

    /**
     * Получить список всех тегов на странице.
     */
    public List<String> getAllTags() {
        waitUtils.waitForElementVisible(TAG_LINK);
        List<WebElement> tagElements = driver.findElements(TAG_LINK);
        List<String> tagNames = new ArrayList<>();
        for (WebElement tag : tagElements) {
            tagNames.add(tag.getText());
        }
        return tagNames;
    }

    /**
     * Нажать кнопку "Next" для перехода на следующую страницу.
     */
    public HomePage clickNext() {
        waitUtils.waitForElementClickable(NEXT_BUTTON);
        WebElement next = driver.findElement(NEXT_BUTTON);
        if (next.isEnabled()) {
            next.click();
            waitUtils.waitForPageLoaded();
        }
        return this;
    }

    /**
     * Проверить, что кнопка Next доступна.
     */
    public boolean isNextButtonVisible() {
        waitUtils.waitForElementVisible(NEXT_BUTTON);
        return driver.findElement(NEXT_BUTTON).isDisplayed();
    }

    /**
     * Проверить, что цитаты отображаются на странице.
     */
    public boolean areQuotesDisplayed() {
        return getQuotesCount() > 0;
    }

    /**
     * Кликнуть на тег по имени.
     *
     * @param tagName имя тега (например, "humor", "life")
     */
    public HomePage clickTag(String tagName) {
        // Используем облако тегов справа — теги уникальны
        By tagLocator = By.cssSelector(".tags-box a.tag[href*='/tag/" + tagName.toLowerCase() + "']");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement tagLink = wait.until(ExpectedConditions.elementToBeClickable(tagLocator));
        tagLink.click();
        waitUtils.waitForPageLoaded();
        // Явное ожидание изменения URL — гарантирует переход на страницу тега
        wait.until(ExpectedConditions.urlContains("/tag/" + tagName.toLowerCase()));
        return this;
    }

    /**
     * Получить список авторов на странице.
     */
    public List<String> getAllAuthors() {
        waitUtils.waitForElementVisible(QUOTE_AUTHOR);
        List<WebElement> authorElements = driver.findElements(QUOTE_AUTHOR);
        List<String> authorNames = new ArrayList<>();
        for (WebElement element : authorElements) {
            String text = element.getText();
            text = text.replaceFirst("\\s*About.*$", "");
            authorNames.add(text.trim());
        }
        return authorNames;
    }

    /**
     * Получить список ссылок на страницы авторов.
     */
    public List<String> getAllAuthorUrls() {
        List<WebElement> authorLinkElements = driver.findElements(AUTHOR_LINK);
        List<String> urls = new ArrayList<>();
        for (WebElement element : authorLinkElements) {
            urls.add(element.getAttribute("href"));
        }
        return urls;
    }

    /**
     * Перейти на страницу автора по клику на ссылку автора.
     *
     * @param authorName имя автора
     */
    public void navigateToAuthor(String authorName) {
        // a.author[href*='/author/'] — ссылка автора, содержит имя в тексте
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
    }

    /**
     * Проверить, что ссылка Login отображается и содержит правильный URL.
     */
    public boolean isLoginLinkPresent() {
        waitUtils.waitForElementVisible(LOGIN_LINK);
        WebElement loginLink = driver.findElement(LOGIN_LINK);
        return loginLink.isDisplayed()
                && loginLink.getAttribute("href").endsWith("/login");
    }
}
