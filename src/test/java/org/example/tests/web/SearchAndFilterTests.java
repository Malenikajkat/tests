package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.HomePage;
import org.example.pages.web.SearchPage;
import org.example.pages.web.TagPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Тесты для поиска и фильтрации на quotes.toscrape.com.
 * Параметризация по ключевым словам вынесена в @DataProvider.
 */
public class SearchAndFilterTests extends BaseWebTest {

    /**
     * DataProvider для параметризации поиска по ключевым словам.
     * Покрывает ключевые теги: life, love, humor.
     */
    @DataProvider(name = "searchKeywords")
    public Object[][] searchKeywordsProvider() {
        return new Object[][]{
                {"life"},
                {"love"},
                {"humor"}
        };
    }

    /**
     * Параметризованный поиск по ключевым словам из DataProvider.
     * Заменяет отдельные тесты testSearchByKeyword и testSearchByKeywordLove.
     */
    @Test(priority = 1, dataProvider = "searchKeywords", dataProviderClass = SearchAndFilterTests.class)
    public void testSearchByKeyword(String keyword) {
        goToHomePage();
        SearchPage searchPage = initPage(SearchPage.class);

        searchPage.search(keyword);

        Assert.assertTrue(searchPage.areResultsDisplayed(),
                "Результаты поиска не должны быть пустыми для запроса '" + keyword + "'");
        Assert.assertTrue(searchPage.getResultsCount() > 0,
                "Должны быть найдены результаты для запроса '" + keyword + "'");
    }

    /**
     * Тест: Поиск с нажатием Enter.
     * Сценарий: Ввести запрос -> Нажать Enter -> Проверить результаты.
     */
    @Test(priority = 2)
    public void testSearchWithEnterKey() {
        goToHomePage();
        SearchPage searchPage = initPage(SearchPage.class);

        searchPage.searchWithEnter("books");

        Assert.assertTrue(searchPage.areResultsDisplayed(),
                "Результаты поиска не должны быть пустыми для запроса 'books'");
    }

    /**
     * Тест: Фильтрация по тегу "humor".
     * Сценарий: Кликнуть на тег "humor" -> Проверить что цитаты отображаются.
     */
    @Test(priority = 3)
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
     * Тест: Фильтрация по тегу "life".
     * Сценарий: Кликнуть на тег "life" -> Проверить что цитаты отображаются.
     */
    @Test(priority = 4)
    public void testFilterByTagLife() {
        goToHomePage();
        TagPage tagPage = initPage(TagPage.class);

        tagPage.clickTag("life");

        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Цитаты с тегом 'life' должны отображаться");
    }

    /**
     * Тест: Переход на страницу логина и проверка URL.
     * Сценарий: Открыть главную -> Кликнуть на Login -> Проверить что открылась правильная страница.
     */
    @Test(priority = 5)
    public void testLoginPageOpensCorrectly() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        Assert.assertTrue(homePage.isLoginLinkPresent(),
                "Ссылка 'Login' должна отображаться на главной странице");

        // Кликаем на ссылку Login
        homePage.getLoginLink().click();
        waitUtils.waitForPageLoaded();

        // Проверяем что открылась правильная страница
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.endsWith("/login"),
                "Ожидался URL '/login', получено: " + currentUrl);

        String pageTitle = driver.getTitle();
        Assert.assertTrue(pageTitle.toLowerCase().contains("login"),
                "Ожидался заголовок страницы с 'Login', получено: " + pageTitle);
    }

    /**
     * После каждого метода — переход на главную для изоляции тестов.
     */
    @BeforeMethod
    public void goToHomeBeforeMethod() {
        goToHomePage();
    }

    @AfterMethod
    public void goToHomeAfterMethod() {
        if (driver != null) {
            goToHomePage();
        }
    }
}
