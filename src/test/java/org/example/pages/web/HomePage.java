package org.example.pages.web;

import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object для главной страницы quotes.toscrape.com.
 */
public class HomePage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов — константы класса для корректного выделения локаторов
    private static final By QUOTE_ELEMENT = By.cssSelector(".quote");
    private static final By QUOTE_TEXT = By.cssSelector(".quote .text");
    private static final By QUOTE_AUTHOR = By.cssSelector(".quote .author");
    private static final By TAG_LINK = By.cssSelector(".quote .tags a.tag");
    private static final By NEXT_BUTTON = By.cssSelector(".next a");
    private static final By PREV_BUTTON = By.cssSelector(".prev a");
    private static final By LOGIN_LINK = By.cssSelector(".col-md-8 a[href=\"/login\"]");
    private static final By PAGE_TITLE = By.cssSelector("h1.title");
    private static final By SEARCH_BOX = By.id("search-box");
    private static final By SEARCH_BUTTON = By.cssSelector("#search-button");

    @FindBy(css = ".quote")
    private List<WebElement> quotes;

    @FindBy(css = ".quote .text")
    private List<WebElement> quoteTexts;

    @FindBy(css = ".quote .author")
    private List<WebElement> quoteAuthors;

    @FindBy(css = ".quote .tags a")
    private List<WebElement> tags;

    @FindBy(css = ".next a")
    private WebElement nextButton;

    @FindBy(css = ".prev a")
    private WebElement prevButton;

    @FindBy(css = ".col-md-8 a[href=\"/login\"]")
    private WebElement loginLink;

    @FindBy(css = "h1.title")
    private WebElement pageTitle;

    @FindBy(id = "search-box")
    private WebElement searchInput;

    @FindBy(css = "#search-button")
    private WebElement searchButton;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Получить ссылку Login.
     */
    public WebElement getLoginLink() {
        waitUtils.waitForElementVisible(LOGIN_LINK);
        return loginLink;
    }

    /**
     * Получить список всех цитат на странице.
     */
    public List<WebElement> getQuotes() {
        waitUtils.waitForElementVisible(QUOTE_ELEMENT);
        return quotes;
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
        List<WebElement> quoteTexts = driver.findElements(QUOTE_TEXT);
        if (!quoteTexts.isEmpty()) {
            String text = quoteTexts.get(0).getText();
            return text.replace("\"", "").trim();
        }
        return "";
    }

    /**
     * Получить автора первой цитаты.
     */
    public String getFirstQuoteAuthor() {
        List<WebElement> quoteAuthors = driver.findElements(QUOTE_AUTHOR);
        if (!quoteAuthors.isEmpty()) {
            return quoteAuthors.get(0).getText().trim();
        }
        return "";
    }

    /**
     * Получить список всех тегов на странице.
     */
    public List<String> getAllTags() {
        List<WebElement> tagElements = driver.findElements(TAG_LINK);
        return tagElements.stream()
                .map(WebElement::getText)
                .toList();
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
        return driver.findElements(NEXT_BUTTON).size() > 0;
    }

    /**
     * Получить заголовок страницы.
     */
    public String getPageTitle() {
        return pageTitle.getText();
    }

    /**
     * Получить список авторов на странице.
     */
    public List<String> getAllAuthors() {
        List<WebElement> authorElements = driver.findElements(QUOTE_AUTHOR);
        return authorElements.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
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
        waitUtils.waitForElementClickable(By.linkText(tagName));
        WebElement tagLink = driver.findElement(By.linkText(tagName));
        tagLink.click();
        waitUtils.waitForPageLoaded();
        return this;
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
