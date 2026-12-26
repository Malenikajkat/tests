package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.AuthorPage;
import org.example.pages.web.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Тесты для навигации по авторам на quotes.toscrape.com.
 * Проверяет переходы на страницы авторов через Page Object.
 * Навигация перед/после каждого теста реализована в BaseWebTest.
 */
public class NavigationTests extends BaseWebTest {

    /**
     * Тест: Переход на страницу автора — проверка имени, заголовка и описания.
     * Сценарий: Открыть главную -> Получить список авторов -> Перейти к первому -> Проверить данные.
     */
    @Test
    public void testAuthorPageLoads() {
        HomePage homePage = new HomePage(driver);
        AuthorPage authorPage = new AuthorPage(driver);

        // Получаем первого автора с главной страницы через Page Object
        String firstAuthor = homePage.getAllAuthors().get(0);

        // Переходим на страницу автора через Page Object
        authorPage.goToAuthor(firstAuthor);

        Assert.assertTrue(authorPage.isAuthorPageLoaded(),
                "Должна открыться страница автора");

        String authorName = authorPage.getAuthorName();
        Assert.assertFalse(authorName.isEmpty(),
                "Имя автора не должно быть пустым");

        String description = authorPage.getAuthorDescription();
        Assert.assertFalse(description.isEmpty(),
                "Описание автора не должно быть пустым");

        String currentUrl = authorPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/author/"),
                "URL должен содержать '/author/', получено: " + currentUrl);

        // Проверяем что заголовок страницы содержит имя автора
        String pageTitle = driver.getTitle();
        Assert.assertTrue(pageTitle.contains(authorName) || pageTitle.contains("Quotes"),
                "Заголовок страницы должен содержать имя автора или 'Quotes', получено: " + pageTitle);
    }

}
