package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.TagPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Тесты для фильтрации по тегам на quotes.toscrape.com.
 * Каждая проверка тега — отдельный тестовый метод.
 * Все локаторы и логика — в HomePage и TagPage.
 * Навигация перед/после каждого теста реализована в BaseWebTest.
 */
public class FilterTests extends BaseWebTest {

    /**
     * Тест: Фильтрация по тегу (параметризованный — humor, life).
     * Объединяет логику testFilterByTagHumor и testFilterByTagLife.
     */
    @Test(dataProvider = "tagNames")
    public void testFilterByTag(String tagName) {
        TagPage tagPage = TagPage.openFromHome(driver, tagName);

        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Цитаты с тегом '" + tagName + "' должны отображаться");
        Assert.assertTrue(tagPage.getQuotesCount() > 0,
                "Должны быть найдены цитаты с тегом '" + tagName + "'");
    }

    /**
     * Тест: Переход на страницу тега через главную — проверка URL и h3.
     */
    @Test(dataProvider = "tagNames")
    public void testTagPageLoadsFromHomePage(String tagName) {
        TagPage tagPage = TagPage.openFromHome(driver, tagName);

        String currentUrl = tagPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/tag/" + tagName.toLowerCase()),
                "URL должен содержать '/tag/" + tagName + "', получено: " + currentUrl);

        String h3 = tagPage.getPageH3Text();
        Assert.assertTrue(h3.toLowerCase().contains(tagName.toLowerCase()),
                "h3 должен содержать '" + tagName + "', получено: " + h3);

        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Цитаты на странице тега должны отображаться");
    }

    @DataProvider(name = "tagNames")
    public Object[][] tagNamesProvider() {
        return new Object[][]{
                {"humor"},
                {"life"}
        };
    }
}
