package org.example.pages.web;

import org.example.utils.ConfigLoader;
import org.example.utils.TestUtils;
import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object для главной страницы quotes.toscrape.com.
 */
public class HomePage {

    private static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");
    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов — актуальные для quotes.toscrape.com
    private static final By QUOTE_ELEMENT = By.cssSelector(".quote");
    private static final By QUOTE_TEXT = By.cssSelector(".quote span.text");
    private static final By QUOTE_AUTHOR = By.cssSelector(".quote small.author");
    private static final By AUTHOR_LINK = By.cssSelector(".quote a[href*=\"/author/\"]");
    private static final By TAG_LINK = By.cssSelector(".quote .tags a.tag");
    private static final By NEXT_BUTTON = By.cssSelector(".next a");
    private static final By LOGIN_LINK = By.cssSelector(".col-md-8 a[href='/login']");
    private static final By PAGE_H1 = By.cssSelector("h1");
    // Локаторы внутри отдельной цитаты (используются в тестовых классах)
    private static final By QUOTE_AUTHOR_IN_QUOTE = By.cssSelector("small.author");
    private static final By QUOTE_TAGS_IN_QUOTE = By.cssSelector(".tags a.tag");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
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
     * Кликнуть на тег по имени и перейти на страницу тега.
     *
     * @param tagName имя тега (например, "humor", "life")
     * @return TagPage для дальнейших проверок
     */
    public TagPage clickTag(String tagName) {
        By tagLocator = By.linkText(tagName.toLowerCase());
        waitUtils.waitForElementClickable(tagLocator);
        WebElement tagLink = driver.findElement(tagLocator);
        tagLink.click();
        waitUtils.waitForPageLoaded();
        waitUtils.waitForElementLocated(By.cssSelector("h3"));
        return new TagPage(driver);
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
            urls.add(element.getDomAttribute("href"));
        }
        return urls;
    }

    /**
     * Перейти на страницу автора по прямому URL.
     *
     * @param authorName имя автора
     * @return AuthorPage для дальнейших проверок
     */
    public AuthorPage navigateToAuthor(String authorName) {
        String slug = TestUtils.slugOf(authorName);
        String authorUrl = BASE_URL + "/author/" + slug + "/";
        driver.get(authorUrl);
        waitUtils.waitForPageLoaded();
        waitUtils.waitForElementVisible(By.cssSelector("h3"));
        return new AuthorPage(driver);
    }

    /**
     * Проверить, что ссылка Login отображается и содержит правильный URL.
     */
    public boolean isLoginLinkPresent() {
        waitUtils.waitForElementVisible(LOGIN_LINK);
        WebElement loginLink = driver.findElement(LOGIN_LINK);
        return loginLink.isDisplayed()
                && loginLink.getDomAttribute("href").endsWith("/login");
    }

    /**
     * Получить текст автора конкретной цитаты (по индексу).
     *
     * @param index индекс цитаты
     * @return текст автора
     * @throws IndexOutOfBoundsException если индекс вне диапазона
     */
    public String getQuoteAuthorText(int index) {
        waitUtils.waitForElementVisible(QUOTE_ELEMENT);
        List<WebElement> quotes = driver.findElements(QUOTE_ELEMENT);
        if (index < 0 || index >= quotes.size()) {
            throw new IndexOutOfBoundsException(
                    "Индекс " + index + " вне диапазона [0, " + quotes.size() + ")");
        }
        WebElement authorEl = quotes.get(index).findElement(QUOTE_AUTHOR_IN_QUOTE);
        return authorEl.getText().replaceFirst("\\s*About.*$", "").trim();
    }

    /**
     * Получить список тегов конкретной цитаты (по индексу).
     *
     * @param index индекс цитаты
     * @return список тегов
     * @throws IndexOutOfBoundsException если индекс вне диапазона
     */
    public List<String> getQuoteTagsList(int index) {
        waitUtils.waitForElementVisible(QUOTE_ELEMENT);
        List<WebElement> quotes = driver.findElements(QUOTE_ELEMENT);
        if (index < 0 || index >= quotes.size()) {
            throw new IndexOutOfBoundsException(
                    "Индекс " + index + " вне диапазона [0, " + quotes.size() + ")");
        }
        List<WebElement> tagEls = quotes.get(index).findElements(QUOTE_TAGS_IN_QUOTE);
        List<String> tagNames = new ArrayList<>();
        for (WebElement tag : tagEls) {
            tagNames.add(tag.getText());
        }
        return tagNames;
    }

    /**
     * Получить текст заголовка h1 на странице.
     */
    public String getH1Text() {
        waitUtils.waitForElementVisible(PAGE_H1);
        return driver.findElement(PAGE_H1).getText();
    }

    /**
     * Перейти на главную страницу.
     *
     * @return this для fluent API
     */
    public HomePage goToHomePage() {
        driver.get(BASE_URL);
        waitUtils.waitForPageLoaded();
        return this;
    }

    /**
     * Перейти на страницу тега по имени через клик на главной.
     *
     * @param tagName имя тега (например, "humor", "life")
     * @return TagPage для дальнейших проверок
     */
    public TagPage goToTag(String tagName) {
        return clickTag(tagName);
    }
}
