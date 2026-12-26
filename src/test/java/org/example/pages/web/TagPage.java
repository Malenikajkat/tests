package org.example.pages.web;

import org.example.utils.ConfigLoader;
import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object для страниц тегов на quotes.toscrape.com.
 */
public class TagPage {

    private static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");
    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов
    private static final By TAG_TITLE = By.cssSelector("h3");
    private static final By QUOTE_ELEMENT = By.cssSelector(".quote");
    private static final By NEXT_BUTTON = By.cssSelector(".next a");

    public TagPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    /**
     * Кликнуть на тег с главной страницы.
     *
     * @param tagName имя тега (например, "life", "humor", "books")
     * @return this для fluent API
     */
    public TagPage clickTag(String tagName) {
        By tagLocator = By.linkText(tagName.toLowerCase());
        waitUtils.waitForElementClickable(tagLocator);
        WebElement tagLink = driver.findElement(tagLocator);
        tagLink.click();
        waitUtils.waitForPageLoaded();
        return this;
    }

    /**
     * Перейти на страницу тега по имени.
     *
     * @param tagName имя тега (например, "life", "humor", "books")
     * @return this для fluent API
     */
    public TagPage openTagPage(String tagName) {
        String tagUrl = BASE_URL + "/tag/" + tagName.toLowerCase() + "/";
        driver.get(tagUrl);
        waitUtils.waitForPageLoaded();
        waitUtils.waitForElementVisible(QUOTE_ELEMENT);
        return this;
    }

    /**
     * Проверить, что страница тега загружена.
     *
     * @param tagName ожидаемое имя тега в URL
     */
    public boolean isTagPageLoaded(String tagName) {
        return getCurrentUrl().contains("/tag/" + tagName.toLowerCase() + "/");
    }

    /**
     * Получить текущий URL страницы.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Проверить, что цитаты отображаются на странице.
     */
    public boolean areQuotesDisplayed() {
        return driver.findElements(QUOTE_ELEMENT).size() > 0;
    }

    /**
     * Получить количество цитат на странице.
     */
    public int getQuotesCount() {
        return driver.findElements(QUOTE_ELEMENT).size();
    }

    /**
     * Получить список текстов всех цитат на странице.
     */
    public List<String> getQuoteTextsOnPage() {
        List<WebElement> quotes = driver.findElements(QUOTE_ELEMENT);
        List<String> texts = new ArrayList<>();
        for (WebElement quote : quotes) {
            try {
                WebElement textEl = quote.findElement(By.cssSelector("span.text"));
                String text = textEl.getText();
                // Убираем тег-часть из текста
                int tagsIndex = text.indexOf("tag(s)");
                if (tagsIndex > 0) {
                    text = text.substring(0, tagsIndex);
                }
                texts.add(text.replace("\"", "").trim());
            } catch (Exception e) {
                texts.add("");
            }
        }
        return texts;
    }

    /**
     * Получить заголовок страницы.
     */
    public String getPageTitle() {
        try {
            waitUtils.waitForElementVisible(TAG_TITLE);
            return driver.findElement(TAG_TITLE).getText().trim();
        } catch (Exception e) {
            return driver.getTitle();
        }
    }

    /**
     * Получить текст h3-заголовка на странице тега.
     */
    public String getPageH3Text() {
        try {
            waitUtils.waitForElementVisible(TAG_TITLE);
            return driver.findElement(TAG_TITLE).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Проверить, что кнопка Next доступна.
     */
    public boolean isNextButtonVisible() {
        try {
            waitUtils.waitForElementVisible(NEXT_BUTTON);
            return driver.findElement(NEXT_BUTTON).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Перейти на страницу тега через главную (open home -> click tag).
     *
     * @param driver    WebDriver
     * @param tagName   имя тега (например, "humor", "life")
     * @return TagPage для дальнейших проверок
     */
    public static TagPage openFromHome(WebDriver driver, String tagName) {
        HomePage home = new HomePage(driver);
        home.goToHomePage();
        return home.goToTag(tagName);
    }
}
