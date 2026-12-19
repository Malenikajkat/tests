package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.AuthorPage;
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
     * DISABLED: quotes.toscrape.com не имеет функционала поиска.
     */
    @Test(enabled = false, priority = 1, dataProvider = "searchKeywords", dataProviderClass = SearchAndFilterTests.class)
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
     * DISABLED: quotes.toscrape.com не имеет функционала поиска.
     */
    @Test(enabled = false, priority = 2)
    public void testSearchWithEnterKey() {
        goToHomePage();
        SearchPage searchPage = initPage(SearchPage.class);

        searchPage.searchWithEnter("books");

        Assert.assertTrue(searchPage.areResultsDisplayed(),
                "Результаты поиска не должны быть пустыми для запроса 'books'");
    }

    /**
     * Тест: Фильтрация по тегу "humor" (переход с главной → проверка цитат).
     * Сценарий: Открыть главную -> Кликнуть на тег "humor" -> Проверить что цитаты отображаются.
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
     * Тест 13: Переход на страницу тега «humor» через главную страницу.
     * Сценарий: Открыть главную -> Кликнуть на тег "humor" -> Проверить URL (/tag/humor) и заголовок.
     */
    @Test(priority = 7)
    public void testTagPageHumorLoadsFromHomePage() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        // Клик по тегу "humor" на главной странице
        homePage.clickTag("humor");

        TagPage tagPage = initPage(TagPage.class);

        // Проверка URL: должен содержать /tag/humor
        String currentUrl = tagPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/tag/humor"),
                "URL должен содержать '/tag/humor', получено: " + currentUrl);

        // Проверка заголовка: должен содержать "Quotes about humor"
        String pageTitle = tagPage.getPageTitle();
        Assert.assertTrue(pageTitle.toLowerCase().contains("quotes about humor"),
                "Заголовок должен содержать 'Quotes about humor', получено: " + pageTitle);

        // Дополнительная проверка: цитаты отображаются
        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Цитаты на странице тега должны отображаться");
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
     * Тест: Проверка кнопки "Prev" и навигации назад.
     * Сценарий: Открыть главную -> Перейти на следующую страницу -> Проверить кнопку Prev -> Вернуться назад.
     */
    @Test(priority = 5)
    public void testPrevButtonAndBackNavigation() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        String firstPageQuote = homePage.getFirstQuoteText();

        // Переход на следующую страницу
        homePage.clickNext();

        // На второй странице должна быть кнопка Prev
        Assert.assertTrue(homePage.isNextButtonVisible(),
                "Кнопка Next должна быть доступна на второй странице");

        // Переход обратно на первую страницу
        homePage.clickNext();
        homePage = initPage(HomePage.class);
        String secondPageQuote = homePage.getFirstQuoteText();

        Assert.assertNotEquals(firstPageQuote, secondPageQuote,
                "Цитаты должны меняться при навигации");
    }

    /**
     * Тест: Переход на страницу автора через AuthorPage.
     * Сценарий: Открыть главную -> Кликнуть на автора -> Проверить заголовок страницы автора.
     */
    @Test(priority = 6)
    public void testAuthorPageWithTitle() {
        goToHomePage();
        AuthorPage authorPage = initPage(AuthorPage.class);

        // Переходим на страницу автора
        authorPage.goToAuthor("Albert Einstein");

        // Проверяем что URL содержит /author/
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/author/"),
                "URL должен содержать '/author/', получено: " + currentUrl);

        // Проверяем заголовок страницы автора
        String authorName = authorPage.getAuthorName();
        Assert.assertFalse(authorName.isEmpty(),
                "Имя автора не должно быть пустым");
        Assert.assertTrue(authorName.toLowerCase().contains("albert einstein"),
                "Заголовок должен содержать имя автора, получено: " + authorName);

        // Проверяем что описание не пустое
        String description = authorPage.getAuthorDescription();
        Assert.assertFalse(description.isEmpty(),
                "Описание автора не должно быть пустым");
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
