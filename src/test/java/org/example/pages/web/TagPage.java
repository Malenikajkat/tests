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
 * Page Object для страницы с тегами на quotes.toscrape.com.
 */
public class TagPage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // Локаторы элементов — константы класса для корректного выделения локаторов
    private static final By TAG_QUOTE = By.cssSelector(".quote");

    @FindBy(css = ".quote")
    private List<WebElement> tagQuotes;

    public TagPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Перейти по ссылке тега.
     */
    public TagPage clickTag(String tagName) {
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
     * Получить количество цитат с данным тегом.
     */
    public int getQuotesCount() {
        return tagQuotes.size();
    }

    /**
     * Проверить, что цитаты отображаются.
     */
    public boolean areQuotesDisplayed() {
        return getQuotesCount() > 0;
    }

    /**
     * Получить текущий URL страницы тега.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Получить заголовок страницы тега.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
}
