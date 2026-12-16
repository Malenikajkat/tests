package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.HomePage;
import org.example.pages.web.SearchPage;
import org.example.pages.web.TagPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Тесты для поиска и фильтрации на quotes.toscrape.com.
 */
public class SearchAndFilterTests extends BaseWebTest {

    /**
     * Тест 5: Поиск цитат по ключевому слову "life".
     * Сценарий: Ввести "life" в поиск -> Нажать Search -> Проверить результаты.
     */
    @Test(priority = 1)
    public void testSearchByKeyword() {
        goToHomePage();
        SearchPage searchPage = initPage(SearchPage.class);

        searchPage.search("life");

        Assert.assertTrue(searchPage.areResultsDisplayed(),
                "Результаты поиска не должны быть пустыми для запроса 'life'");
        Assert.assertTrue(searchPage.getResultsCount() > 0,
                "Должны быть найдены результаты для запроса 'life'");
    }

    /**
     * Тест 6: Поиск цитат по ключевому слову "love".
     * Сценарий: Ввести "love" в поиск -> Проверить результаты.
     */
    @Test(priority = 2)
    public void testSearchByKeywordLove() {
        goToHomePage();
        SearchPage searchPage = initPage(SearchPage.class);

        searchPage.search("love");

        Assert.assertTrue(searchPage.areResultsDisplayed(),
                "Результаты поиска не должны быть пустыми для запроса 'love'");
        Assert.assertTrue(searchPage.getResultsCount() > 0,
                "Должны быть найдены результаты для запроса 'love'");
    }

    /**
     * Тест 7: Поиск с нажатием Enter.
     * Сценарий: Ввести запрос -> Нажать Enter -> Проверить результаты.
     */
    @Test(priority = 3)
    public void testSearchWithEnterKey() {
        goToHomePage();
        SearchPage searchPage = initPage(SearchPage.class);

        searchPage.searchWithEnter("books");

        Assert.assertTrue(searchPage.areResultsDisplayed(),
                "Результаты поиска не должны быть пустыми для запроса 'books'");
    }

    /**
     * Тест 8: Фильтрация по тегу "humor".
     * Сценарий: Кликнуть на тег "humor" -> Проверить что цитаты отображаются.
     */
    @Test(priority = 4)
    public void testFilterByTag() {
        goToHomePage();
        TagPage tagPage = initPage(TagPage.class);

        tagPage.clickTag("humor");

        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Цитаты с тегом 'humor' должны отображаться");
        Assert.assertTrue(tagPage.getQuotesCount() > 0,
                "Должны быть найдены цитаты с тегом 'humor'");
    }

    /**
     * Тест 9: Фильтрация по тегу "life".
     * Сценарий: Кликнуть на тег "life" -> Проверить что цитаты отображаются.
     */
    @Test(priority = 5)
    public void testFilterByTagLife() {
        goToHomePage();
        TagPage tagPage = initPage(TagPage.class);

        tagPage.clickTag("life");

        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Цитаты с тегом 'life' должны отображаться");
    }

    /**
     * Тест 10: Проверка что кнопка Login отображается на главной странице.
     * Сценарий: Открыть главную -> Проверить наличие ссылки Login.
     */
    @Test(priority = 6)
    public void testLoginLinkIsPresent() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        Assert.assertTrue(homePage.isLoginLinkPresent(),
                "Ссылка 'Login' должна отображаться на главной странице");
    }
}
