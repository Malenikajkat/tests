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

    // Локаторы элементов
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
        waitUtils.waitForElementVisible(By.cssSelector(".col-md-8 a[href=\"/login\"]"));
        return loginLink;
    }

    /**
     * Получить список всех цитат на странице.
     */
    public List<WebElement> getQuotes() {
        waitUtils.waitForElementVisible(By.cssSelector(".quote"));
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
        List<WebElement> quoteTexts = driver.findElements(By.cssSelector(".quote .text"));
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
        List<WebElement> quoteAuthors = driver.findElements(By.cssSelector(".quote .author"));
        if (!quoteAuthors.isEmpty()) {
            return quoteAuthors.get(0).getText().trim();
        }
        return "";
    }

    /**
     * Получить список всех тегов на странице.
     */
    public List<String> getAllTags() {
        List<WebElement> tagElements = driver.findElements(By.cssSelector(".quote .tags a.tag"));
        return tagElements.stream()
                .map(WebElement::getText)
                .toList();
    }

    /**
     * Нажать кнопку "Next" для перехода на следующую страницу.
     */
    public HomePage clickNext() {
        waitUtils.waitForElementClickable(By.cssSelector(".next a"));
        WebElement next = driver.findElement(By.cssSelector(".next a"));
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
        return driver.findElements(By.cssSelector(".next a")).size() > 0;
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
        List<WebElement> authorElements = driver.findElements(By.cssSelector(".quote .author"));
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
        waitUtils.waitForElementVisible(By.cssSelector(".col-md-8 a[href=\"/login\"]"));
        WebElement loginLink = driver.findElement(By.cssSelector(".col-md-8 a[href=\"/login\"]"));
        return loginLink.isDisplayed()
                && loginLink.getAttribute("href").endsWith("/login");
    }
}
