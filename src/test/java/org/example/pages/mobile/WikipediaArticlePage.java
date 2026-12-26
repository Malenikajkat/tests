package org.example.pages.mobile;

import static org.example.pages.mobile.MobileLocators.*;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Page Object для экрана открытой статьи Wikipedia.
 * Содержит методы получения заголовка, проверки контента и навигации.
 */
public class WikipediaArticlePage {

    private static final Logger log = LoggerFactory.getLogger(WikipediaArticlePage.class);

    // Локаторы элементов — константы класса для корректного выделения локаторов
    // Используются MobileLocators для устранения дублирования

    private final io.appium.java_client.android.AndroidDriver driver;
    private final Duration defaultTimeout;

    public WikipediaArticlePage(io.appium.java_client.android.AndroidDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(30);
    }

    /**
     * Получить заголовок текущей открытой статьи.
     * Сначала пытается прочитать из page_title_text, затем из action_bar_title,
     * затем из article_title_text (fallback), и наконец ищет TextView с текстом > 10 символов.
     */
    public String getArticleTitle() {
        WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
        
        // Стратегия 1: основной локатор ARTICLE_TITLE
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE));
            String title = driver.findElement(ARTICLE_TITLE).getText().trim();
            if (!title.isEmpty()) {
                log.debug("Article title (ARTICLE_TITLE): {}", title);
                return title;
            }
        } catch (Exception e) {
            log.debug("ARTICLE_TITLE not found, trying fallback...");
        }

        // Стратегия 2: action_bar_title
        try {
            String title = driver.findElement(ACTION_BAR_TITLE).getText().trim();
            if (!title.isEmpty()) {
                log.debug("Article title (ACTION_BAR_TITLE): {}", title);
                return title;
            }
        } catch (Exception ex) {
            log.debug("ACTION_BAR_TITLE not found, trying fallback...");
        }

        // Стратегия 3: fallback-локатор article_title_text
        try {
            String title = driver.findElement(ARTICLE_TITLE_FALLBACK).getText().trim();
            if (!title.isEmpty()) {
                log.debug("Article title (ARTICLE_TITLE_FALLBACK): {}", title);
                return title;
            }
        } catch (Exception ex) {
            log.debug("ARTICLE_TITLE_FALLBACK not found, trying TextView fallback...");
        }

        // Стратегия 4: ищем TextView с текстом > 10 символов (заголовок статьи)
        try {
            List<WebElement> textViews = driver.findElements(TEXT_VIEW);
            for (WebElement tv : textViews) {
                String text = tv.getText().trim();
                if (text.length() > 10 && text.length() < 200) {
                    log.debug("Article title (TextView fallback): {}", text);
                    return text;
                }
            }
        } catch (Exception ex) {
            log.debug("TextView fallback failed: {}", ex.getMessage());
        }

        log.warn("Could not find article title");
        return "";
    }

    /**
     * Проверить что статья загружена (есть заголовок).
     */
    public boolean isArticleLoaded() {
        String title = getArticleTitle();
        boolean loaded = !title.isEmpty();
        log.debug("Article loaded: {}, title: {}", loaded, title);
        return loaded;
    }

    /**
     * Проверить что статья содержит определённый текст.
     *
     * @param searchText текст, который должен быть в статье
     * @return true если текст найден
     */
    public boolean containsText(String searchText) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            List<WebElement> textViews = driver.findElements(TEXT_VIEW);
            for (WebElement tv : textViews) {
                if (tv.getText().contains(searchText)) {
                    log.debug("Found text '{}' in article.", searchText);
                    return true;
                }
            }
            log.debug("Text '{}' not found in article.", searchText);
            return false;
        } catch (Exception e) {
            log.error("Error checking text in article: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Получить первый абзац текста статьи (первые слова).
     *
     * @return текст первых видимых элементов или пустая строка
     */
    public String getFirstParagraphText() {
        try {
            List<WebElement> textViews = driver.findElements(TEXT_VIEW);
            for (WebElement tv : textViews) {
                String text = tv.getText().trim();
                // Ищем текст длиной > 50 символов (абзац)
                if (text.length() > 50) {
                    log.debug("Found paragraph text: {}", text.substring(0, Math.min(80, text.length())));
                    return text;
                }
            }
        } catch (Exception e) {
            log.error("Error getting first paragraph: {}", e.getMessage());
        }
        return "";
    }

    /**
     * Нажать кнопку «Назад» для возврата к предыдущему экрану.
     */
    public void pressBack() {
        driver.navigate().back();
    }
}
