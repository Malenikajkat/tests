package org.example.pages.web;

import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

/**
 * Page Object для результатов поиска на quotes.toscrape.com.
 */
public class SearchPage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    @FindBy(id = "search-box")
    private WebElement searchInput;

    @FindBy(id = "search-button")
    private WebElement searchButton;

    @FindBy(css = ".quote")
    private List<WebElement> searchResults;

    @FindBy(css = ".control .total")
    private WebElement totalResults;

    public SearchPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Выполнить поиск по заданному тексту.
     */
    public SearchPage search(String query) {
        waitUtils.waitForElementVisible(By.id("search-box"));
        searchInput.clear();
        searchInput.sendKeys(query);
        searchButton.click();
        waitUtils.waitForPageLoaded();
        return this;
    }

    /**
     * Выполнить поиск по заданному тексту с нажатием Enter.
     */
    public SearchPage searchWithEnter(String query) {
        waitUtils.waitForElementVisible(By.id("search-box"));
        searchInput.clear();
        searchInput.sendKeys(query, Keys.RETURN);
        waitUtils.waitForPageLoaded();
        return this;
    }

    /**
     * Ввести текст в поле поиска.
     */
    public SearchPage enterQuery(String query) {
        waitUtils.waitForElementVisible(By.id("search-box"));
        searchInput.clear();
        searchInput.sendKeys(query);
        return this;
    }

    /**
     * Нажать кнопку поиска.
     */
    public SearchPage clickSearch() {
        waitUtils.waitForElementClickable(By.id("search-button"));
        searchButton.click();
        waitUtils.waitForPageLoaded();
        return this;
    }

    /**
     * Получить количество найденных результатов.
     */
    public int getResultsCount() {
        return searchResults.size();
    }

    /**
     * Получить список текстов найденных цитат.
     */
    public List<String> getSearchResultTexts() {
        return searchResults.stream()
                .map(el -> el.findElement(By.cssSelector(".text")).getText().replace("\"", "").trim())
                .toList();
    }

    /**
     * Проверить, что результаты поиска отображаются.
     */
    public boolean areResultsDisplayed() {
        return getResultsCount() > 0;
    }

    /**
     * Получить текст общего количества результатов.
     */
    public String getTotalResultsText() {
        return totalResults.getText();
    }
}
