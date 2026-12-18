package org.example.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object для экрана открытой статьи Wikipedia.
 * Содержит методы получения заголовка и навигации.
 */
public class WikipediaArticlePage {

    // Локаторы элементов
    private static final By ARTICLE_TITLE = By.id("org.wikipedia:id/page_title_text");
    private static final By ACTION_BAR_TITLE = By.id("org.wikipedia:id/action_bar_title");

    private final AndroidDriver driver;
    private final Duration defaultTimeout;

    public WikipediaArticlePage(AndroidDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(30);
    }

    /**
     * Получить заголовок текущей открытой статьи.
     * Сначала пытается прочитать из page_title_text, затем из action_bar_title.
     */
    public String getArticleTitle() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        try {
            // Приоритет: page_title_text (видимый заголовок в статье)
            wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE));
            return driver.findElement(ARTICLE_TITLE).getText().trim();
        } catch (Exception e) {
            // Fallback: action_bar_title (заголовок в панели навигации)
            try {
                return driver.findElement(ACTION_BAR_TITLE).getText().trim();
            } catch (Exception ex) {
                return "";
            }
        }
    }

    /**
     * Проверить что статья загружена (есть заголовок).
     */
    public boolean isArticleLoaded() {
        String title = getArticleTitle();
        return !title.isEmpty();
    }

    /**
     * Нажать кнопку «Назад» для возврата к предыдущему экрану.
     */
    public void pressBack() {
        driver.navigate().back();
    }
}
