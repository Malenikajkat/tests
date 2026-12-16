package org.example.pages.web;

import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

/**
 * Page Object для страницы автора на quotes.toscrape.com.
 */
public class AuthorPage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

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
     * Перейти на страницу автора по ссылке.
     */
    public AuthorPage goToAuthor(String authorLink) {
        waitUtils.waitForElementClickable(By.cssSelector("a[href*=\"/author/\"]"));
        List<WebElement> authorLinks = driver.findElements(By.cssSelector("a[href*=\"/author/\"]"));
        for (WebElement link : authorLinks) {
            if (link.getAttribute("href").contains(authorLink)) {
                link.click();
                waitUtils.waitForPageLoaded();
                break;
            }
        }
        return this;
    }

    /**
     * Получить имя автора.
     */
    public String getAuthorName() {
        waitUtils.waitForElementVisible(By.cssSelector(".author-title"));
        return authorName.getText();
    }

    /**
     * Получить описание автора.
     */
    public String getAuthorDescription() {
        waitUtils.waitForElementVisible(By.cssSelector(".author-description"));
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
