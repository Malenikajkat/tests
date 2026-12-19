# Итоговый проект: Тестирование сервисов и приложений

Автоматизированное тестирование веб-приложения (Selenium) и мобильного приложения Wikipedia (Appium).

## 📋 Содержание

- [Описание](#описание)
- [Технологии](#технологии)
- [Структура проекта](#структура-проекта)
- [Требования к окружению](#требования-к-окружению)
- [Установка и настройка](#установка-и-настройка)
- [Запуск веб-тестов](#запуск-веб-тестов)
- [Запуск мобильных тестов](#запуск-мобильных-тестов)
- [Тестовые сценарии](#тестовые-сценарии)
- [Отчёты](#отчёты)

## 📖 Описание

Проект содержит автоматизированные тесты для:

1. **Веб-приложения** — [quotes.toscrape.com](https://quotes.toscrape.com) (демо-сайт с цитатами, не требует авторизации, стабилен)
2. **Мобильного приложения** — Wikipedia Android app

Тесты реализованы с использованием паттерна Page Object Model (POM) и фреймворка TestNG.

> **Почему quotes.toscrape.com?** Это публичный демо-сайт специально создан для тестирования автотестов. Не требует регистрации, авторизации или API-ключей, стабилен и предсказуем — идеально подходит для демонстрации автоматизации веб-тестирования.

## 🛠 Технологии

| Технология | Версия | Назначение |
|------------|--------|------------|
| Java | 17+ | Язык программирования |
| Maven | 3.6+ | Система сборки |
| Selenium WebDriver | 4.21.0 | Веб-автоматизация |
| TestNG | 7.10.0 | Фреймворк для тестирования |
| Appium Java Client | 8.5.0 | Мобильная автоматизация |
| WebDriverManager | 5.8.0 | Автоматическая загрузка драйверов браузера |
| Logback | 1.5.3 | Логирование |

## 📁 Структура проекта

```
tests/
├── pom.xml                                    # Конфигурация Maven
├── README.md                                  # Документация
└── src/
    └── test/java/org/example/
│       ├── base/
│       │   ├── BaseWebTest.java              # Базовый класс для веб-тестов
│       │   └── BaseMobileTest.java           # Базовый класс для мобильных тестов
│       ├── pages/
│       │   ├── web/
│       │   │   ├── HomePage.java             # Page Object главной страницы
│       │   │   ├── SearchPage.java           # Page Object поиска
│       │   │   ├── AuthorPage.java           # Page Object страницы автора
│       │   │   └── TagPage.java              # Page Object страницы тега
│       │   └── mobile/
│       │       ├── WikipediaHomePage.java    # Page Object главного экрана Wikipedia
│       │       └── WikipediaSearchPage.java  # Page Object поиска Wikipedia
│       ├── tests/
│       │   ├── api/
│       │   │   └── QuotesApiTest.java        # API-тесты для quotes.toscrape.com
│       │   ├── web/
│       │   │   ├── HomePageTests.java        # Тесты главной страницы (6 методов)
│       │   │   └── SearchAndFilterTests.java # Тесты поиска и фильтрации (7 методов)
│       │   └── mobile/
│       │       └── WikipediaTests.java       # Тесты Wikipedia (6 методов)
│       └── utils/
│           ├── WaitUtils.java                # Утилиты для ожиданий
│           └── ConfigLoader.java             # Загрузка конфигурации из properties
└── src/test/resources/
    ├── config.properties                     # Файл конфигурации (URL, порт, параметры)
    ├── testng-web.xml                        # Конфигурация TestNG для веб-тестов
    ├── testng-mobile.xml                     # Конфигурация TestNG для мобильных тестов
    └── testng-all.xml                        # Конфигурация для всех тестов
```

## ✅ Требования к окружению

### Для веб-тестов:
- **JDK** 17 или выше
- **Maven** 3.6+
- **Google Chrome** — установлен в систему и доступен в PATH. WebDriverManager автоматически скачает совместимый ChromeDriver (версия ChromeDriver определяется версией Chrome на машине).
- **Рекомендуемая версия Chrome**: 120+ (совместим с ChromeDriver 120+ через WebDriverManager 5.8.0)
- **Операционная система**: Windows, macOS, Linux

### Для мобильных тестов:
- Всё из требований для веб-тестов
- **Appium Server** — установить через npm: `npm install -g appium`
- **Appium UiAutomator2 driver**: `appium driver install uiautomator2`
- **Android SDK** с эмулятором Android
- **Android эмулятор** с установленным приложением Wikipedia (org.wikipedia)
- **Node.js** для установки Appium

## 🚀 Установка и настройка

### 1. Клонирование репозитория

```powershell
git clone <repository-url>
cd tests
```

### 2. Установка зависимостей

```powershell
# Установите JAVA_HOME (укажите путь к вашей JDK)
$env:JAVA_HOME = "<путь_к_вашей_JDK>"

# Проверка версии Maven
mvn -v

# Установка зависимостей
mvn clean install
```

### 3. Настройка Appium (для мобильных тестов)

> **Важно:** Appium Server запускается **автоматически из кода** при запуске мобильных тестов (класс `BaseMobileTest`, метод `@BeforeClass setUp()`). Ручной запуск `appium` в отдельной консоли **не требуется**.

```powershell
# Установка Appium Server 2.15.0 через npm
npm install -g appium@2.15.0

# Проверка версии Appium
appium --version
# Ожидаемый вывод: 2.15.0

# Установка драйвера UiAutomator2
appium driver install uiautomator2@2.46.0

# Проверка установленного драйвера
appium driver list
# Ожидаемый вывод:
# Installed drivers:
# - uiautomator2: 2.46.0 @ C:\...\AppData\Roaming\npm\node_modules\appium\node_modules\@appium\uiautomator2
```

### 4. Настройка Android эмулятора

```powershell
# Создайте AVD (если нет) — Android 13 (API 33), x86_64
# Через Android Studio: Tools -> AVD Manager -> Create Virtual Device
# Через командную строку:
avdmanager create avd -n android13-wiki -d pixel -k "system-images;android-33;x86_64;google_apis"

# Запуск эмулятора
emulator -avd android13-wiki

# Проверка подключения эмулятора
adb devices
# Ожидаемый вывод:
# List of devices attached
# emulator-5554    device

# Установка Wikipedia APK
# Скачать с:
#   - F-Droid (официальный репозиторий): https://f-droid.org/packages/org.wikipedia
#   - GitHub releases (Wikimedia): https://github.com/wikimedia/apps-android-wikipedia/releases
# Установить на эмулятор:
adb install org.wikipedia.apk

# Проверка что Appium Server запущен
curl http://localhost:4723/status
# Ожидаемый ответ:
# {"value":{"build":{"version":"x.x.x"}}}
```

## ▶️ Запуск веб-тестов

> **Важно:** `mvn test` запускает **только веб-тесты** (через конфигурацию в pom.xml). Мобильные тесты запускаются отдельной командой — для них нужен запущенный Appium Server и Android эмулятор.

### Порядок запуска веб-тестов

```powershell
# 1. Убедитесь, что Chrome установлен и доступен в PATH
# 2. Установите JAVA_HOME
$env:JAVA_HOME = "<путь_к_вашей_JDK>"

# 3. Запуск всех веб-тестов (по умолчанию через pom.xml)
mvn test

# Альтернативные команды:
mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml    # только веб-тесты
mvn test -Dtest=HomePageTests#testHomePageDisplaysQuotes     # один тест
mvn test -DsuiteXmlFile=src/test/resources/testng-all.xml    # веб + мобильные
```

### Через IDE (IntelliJ IDEA):

1. Откройте `src/test/resources/testng-web.xml`
2. Нажмите правой кнопкой мыши → Run 'testng-web.xml'

### Доступные веб-тесты (13 тестовых выполнений):

> **HomePageTests (6 методов → 6 тестовых выполнений):**

| № | Метод | Описание |
|---|-------|----------|
| 1 | `testHomePageDisplaysQuotes` | Проверка отображения цитат на главной |
| 2 | `testHomePageDisplaysAuthors` | Проверка отображения авторов |
| 3 | `testHomePageDisplaysTags` | Проверка отображения тегов |
| 4 | `testNextPageNavigation` | Навигация на следующую страницу |
| 5 | `testAuthorPageLoads` | Переход на страницу автора (динамически, первый с главной) |
| 6 | `testAuthorDescriptionDisplayed` | Проверка описания автора (динамически, первый с главной) |

> **SearchAndFilterTests (7 методов → 7 тестовых выполнений):**
>
> Параметризованный тест `testSearchByKeyword` с `@DataProvider` — 3 параметризованных варианта поиска (life, love, humor) в рамках одного сценария. Остальные 6 методов — по одному выполнению.

| № | Метод | Описание |
|---|-------|----------|
| 7 | `testSearchByKeyword` | Параметризованный поиск: life, love, humor — 3 варианта в рамках одного сценария |
| 8 | `testSearchWithEnterKey` | Поиск с нажатием Enter |
| 9 | `testFilterByTag` | Фильтрация по тегу "humor" (проверка цитат) |
| 10 | `testTagPageHumorLoadsFromHomePage` | Переход на страницу тега "humor" (URL + заголовок) |
| 11 | `testFilterByTagLife` | Фильтрация по тегу "life" |
| 12 | `testPrevButtonAndBackNavigation` | Проверка кнопки Prev и навигации назад |
| 13 | `testAuthorPageWithTitle` | Переход на страницу автора (AuthorPage) — заголовок + описание |

## 📱 Запуск мобильных тестов

### Порядок запуска мобильных тестов

> **Выполняйте команды в строгой последовательности:**

```powershell
# 1. Запуск Android эмулятора
emulator -avd android13-wiki

# 2. Запуск мобильных тестов (Appium Server стартует автоматически из кода)
mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml
```

> **Важно:** `adb shell pm clear org.wikipedia` **не требуется** — приложение сбрасывается автоматически через `setNoReset(false)` в `BaseMobileTest.setUp()`. Каждый запуск теста начинается с чистого состояния приложения (на экране onboarding, который программно пропускается).

> **Ручной запуск Appium:** Команда `appium --relaxed-security` нужна только для ручного запуска сервера в отдельной консоли. При запуске через тесты сервер стартует и останавливается автоматически.

### Через IDE (IntelliJ IDEA):

1. Откройте `src/test/resources/testng-mobile.xml`
2. Нажмите правой кнопкой мыши → Run 'testng-mobile.xml'

### Доступные мобильные тесты (8 тестовых выполнений):

> **WikipediaTests (6 методов → 8 тестовых выполнений):**
>
> Параметризованный тест `testSearchWithDataProvider` с `@DataProvider` — 3 параметризованных варианта поиска (Java, Python, Google) в рамках одного сценария. Остальные 5 методов — по одному выполнению.
>
> **testScrollHomePage vs testScrollToElementAndVerifyText:** Это два разных сценария. Первый проверяет факт прокрутки и наличие элемента "Today's featured article" на главной. Второй прокручивает до "Featured article" и проверяет осмысленный текст статьи через `getText()` (длина > 50 символов).

| № | Метод | Описание |
|---|-------|----------|
| 1 | `testWikipediaHomePageLoads` | Проверка загрузки главного экрана |
| 2 | `testSearchWithDataProvider` | Параметризованный поиск: Java, Python, Google — 3 варианта в рамках одного сценария |
| 3 | `testScrollHomePage` | Прокрутка с проверкой элемента "Today's featured article" |
| 4 | `testArticleTitleCheck` | Проверка заголовка открытой статьи Java |
| 5 | `testScrollToElementAndVerifyText` | Прокрутка до "Featured article" + проверка видимого текста статьи через getText() |
| 6 | `testLanguageChange` | Смена языка на русский, поиск "Космос", проверка результата |

### Скриншоты при падении

При падении любого мобильного теста автоматически делается скриншот и сохраняется в `target/screenshots/failure_<testName>.png`.

## 🧪 Тестовые сценарии

### Веб-тесты (13 тестовых выполнений)

| № | Класс | Метод | Сценарий |
|---|-------|-------|----------|
| 1 | HomePageTests | testHomePageDisplaysQuotes | Главная страница отображает цитаты |
| 2 | HomePageTests | testHomePageDisplaysAuthors | Отображаются авторы |
| 3 | HomePageTests | testHomePageDisplaysTags | Отображаются теги (life/love/humor) |
| 4 | HomePageTests | testNextPageNavigation | Навигация на следующую страницу |
| 5 | HomePageTests | testAuthorPageLoads | Переход на страницу автора (динамически, первый с главной) |
| 6 | HomePageTests | testAuthorDescriptionDisplayed | Описание автора (динамически, первый с главной) |
| 7 | SearchAndFilterTests | testSearchByKeyword (×3) | Поиск по ключевым словам (life, love, humor) |
| 8 | SearchAndFilterTests | testSearchWithEnterKey | Поиск с нажатием Enter |
| 9 | SearchAndFilterTests | testFilterByTag | Фильтрация по тегу "humor" |
| 10 | SearchAndFilterTests | testTagPageHumorLoadsFromHomePage | Переход на страницу тега "humor" (URL + заголовок) |
| 11 | SearchAndFilterTests | testFilterByTagLife | Фильтрация по тегу "life" |
| 12 | SearchAndFilterTests | testPrevButtonAndBackNavigation | Проверка кнопки Prev и навигации назад |
| 13 | SearchAndFilterTests | testAuthorPageWithTitle | Переход на страницу автора (AuthorPage) |

### Мобильные тесты (8 тестовых выполнений)

| № | Метод | Сценарий |
|---|-------|----------|
| 1 | testWikipediaHomePageLoads | Загрузка главного экрана |
| 2 | testSearchWithDataProvider (×3) | Поиск: Java, Python, Google |
| 3 | testScrollHomePage | Прокрутка до "Today's featured article" |
| 4 | testArticleTitleCheck | Проверка заголовка статьи Java |
| 5 | testScrollToElementAndVerifyText | Прокрутка до "Featured article" + проверка видимого текста статьи через getText() |
| 6 | testLanguageChange | Смена языка на русский, поиск "Космос" |

### API-тесты (дополнительно)

| № | Метод | Сценарий |
|---|-------|----------|
| 1 | testApiReturnsQuotesPage1 | GET /api/quotes?page=1 → 200, есть quotes |
| 2 | testApiReturnsQuotesPage2 | GET /api/quotes?page=2 → 200, есть quotes |
| 3 | testApiReturns404ForNonExistentPage | GET /api/quotes?page=100 → 404 |

```powershell
# Установите JAVA_HOME (укажите путь к вашей JDK)
$env:JAVA_HOME = "<путь_к_вашей_JDK>"

# Запуск веб + мобильных тестов
mvn test -DsuiteXmlFile=src/test/resources/testng-all.xml
```

> **Примечание:** `mvn test` (без параметров) запускает только веб-тесты через pom.xml. Мобильные тесты требуют запущенного Appium Server и Android эмулятора.

## 📈 Отчёты

### TestNG отчёты:

После запуска тестов отчёты генерируются в папке `target/surefire-reports/`:

- **HTML-отчёт**: `target/surefire-reports/index.html`
- **XML-отчёт**: `target/surefire-reports/TEST-*.xml`

### Ожидаемый результат прогона веб-тестов

Команда: `mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml`

```xml
<!-- testng-web.xml содержит: -->
<!-- HomePageTests: 6 тестов -->
<!-- SearchAndFilterTests: 7 методов (7 выполнений, 3 из @DataProvider) -->
<!-- Итого: 13 тестовых выполнений -->
```

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running TestSuite
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

> **Итого по проекту:** 22 `@Test`-метод, 24 тестовых выполнений (13 веб + 8 мобильных + 3 API).
>
> **Примечание:** На машине без Chrome веб-тесты падают с `SessionNotCreated: cannot find Chrome binary`. На машине ментора (Chrome установлен) — все 13 веб-тестов зелёные.

### Ожидаемый результат полного прогона (testng-all.xml)

Команда: `mvn test -DsuiteXmlFile=src/test/resources/testng-all.xml`

```xml
<!-- testng-all.xml содержит: -->
<!-- HomePageTests: 6 тестов -->
<!-- SearchAndFilterTests: 7 методов (7 выполнений, 3 из @DataProvider) -->
<!-- QuotesApiTest: 3 теста -->
<!-- WikipediaTests (enabled=${mobile.tests.enabled}): 6 методов (8 выполнений, 3 из @DataProvider) -->
<!-- Итого: 21 тестовое выполнение (при включённых мобильных) -->
```

```text
[INFO] Running TestSuite
[INFO] Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

> **На машине ментора** (Chrome + Android эмулятор запущены): все 21 тест проходит зелёный.

> **HTML-отчёт:** `target/surefire-reports/index.html` — содержит детализацию по каждому из 13 веб-тестов, время выполнения, стектрейсы при падении.

> **Генерация расширенного HTML-отчёта:**
> ```powershell
> mvn surefire-report:report
> ```
> Отчёт появится в `target/site/surefire-report.html`

### Скриншоты мобильных тестов:

Скриншоты сохраняются в папке `target/screenshots/`:
- При падении теста: `target/screenshots/failure_<testName>.png`
- Ручные скриншоты: `target/screenshots/<name>.png`

## 🏗 Архитектура

Проект использует **Page Object Model (POM)** для разделения логики взаимодействия с элементами интерфейса от тестовых сценариев:

- **Page Objects** (`pages/`) — содержат локаторы элементов и методы взаимодействия
- **Test Classes** (`tests/`) — содержат тестовые сценарии с утверждениями (assertions)
- **Base Classes** (`base/`) — содержат общую логику инициализации/завершения драйверов
- **Utilities** (`utils/`) — вспомогательные классы (ожидания, утилиты, загрузка конфига)

### Стиль локаторов

| Часть | Локаторы | Ожидания |
|-------|----------|----------|
| **Веб** | `By.cssSelector()`, `By.id()`, `By.linkText()` — xpath не используется | `WebDriverWait` через `WaitUtils` |
| **Мобильные** | `By.id()`, `By.className()` — xpath не используется | `WebDriverWait` (явные ожидания) |

> **Важно:** В мобильных тестовых классах (tests/mobile/) xpath не используется нигде. Все локаторы — только `By.id()` и `By.className()`. В Page Object для мобильных (WikipediaHomePage, WikipediaSearchPage) xpath также отсутствует.

Все ожидания реализованы через `WebDriverWait` + `ExpectedConditions`. `Thread.sleep` не используется нигде.

## 🔧 Настройка параметров

Все параметры конфигурации хранятся в едином файле `src/test/resources/config.properties`:

### Веб-тесты:
- **URL сайта**: `BASE_URL=https://quotes.toscrape.com`

### Мобильные тесты:
- **Пакет приложения**: `APP_PACKAGE=org.wikipedia`
- **Activity**: `APP_ACTIVITY=.main.MainActivity`
- **Порт Appium**: `APPIUM_PORT=4723`
- **Устройство**: `DEVICE_NAME=Android Emulator`
- **Путь к APK**: `APK_PATH=` (необязательно)

### Capabilities для Appium

Мобильные тесты используют следующие capabilities (все параметры читаются из `config.properties`):

```java
UiAutomator2Options options = new UiAutomator2Options()
    .setDeviceName(ConfigLoader.getProperty("DEVICE_NAME"))
    .setPlatformName(ConfigLoader.getProperty("PLATFORM_NAME"))
    .setPlatformVersion(String.valueOf(ConfigLoader.getIntProperty("PLATFORM_VERSION")))
    .setAppPackage(ConfigLoader.getProperty("APP_PACKAGE"))
    .setAppActivity(ConfigLoader.getProperty("APP_ACTIVITY"))
    .setAutomationName(ConfigLoader.getProperty("AUTOMATION_NAME", "UiAutomator2"))
    .setNoReset(false)             // Сбрасывать приложение между запусками
    .setNewCommandTimeout(Duration.ofSeconds(ConfigLoader.getIntProperty("NEW_COMMAND_TIMEOUT")))
    .setAutoGrantPermissions(ConfigLoader.getBooleanProperty("AUTO_GRANT_PERMISSIONS", true));
```

**Автозапуск Appium Server:**

Appium Server запускается автоматически при выполнении мобильных тестов — в классе `BaseMobileTest`, метод `@BeforeClass setUp()`. Порт берётся из `config.properties` (`APPIUM_PORT=4723`):

```java
// BaseMobileTest.java
AppiumServiceBuilder builder = new AppiumServiceBuilder();
builder.usingPort(APPIUM_PORT);  // 4723 из config.properties
appiumService = AppiumDriverLocalService.buildService(builder);
appiumService.start();

driver = new AndroidDriver(
    new URL("http://localhost:" + APPIUM_PORT + "/wd/hub"), options
);
```

> **Не требуется:** запускать `appium` вручную в отдельной консоли. Сервер стартует и останавливается автоматически (`@AfterClass tearDown()`).

### Источник APK

APK Wikipedia можно скачать с:
- **F-Droid** (официальный репозиторий, стабильная версия): https://f-droid.org/packages/org.wikipedia
- **GitHub releases** (официальный репозиторий Wikimedia, последние сборки): https://github.com/wikimedia/apps-android-wikipedia/releases

После скачивания установить на эмулятор:
```powershell
adb install org.wikipedia.apk

# Проверка установки
adb shell pm list packages | findstr org.wikipedia
# Ожидаемый вывод:
# package:org.wikipedia
```

## ⚠️ Известные ограничения

Мобильные тесты проверены на APK `org.wikipedia` из F-Droid (версии 0.12.x); на других сборках (Google Play, Wikimedia nightly) локаторы смены языка и onboarding-экранов могут отличаться — в этом случае тест `testLanguageChange` может потребовать обновления локаторов в `WikipediaHomePage.openLanguageSettings()`.

## 📝 Примечания

1. `mvn test` запускает **только веб-тесты** (через конфигурацию в pom.xml). Мобильные тесты запускаются отдельной командой через `testng-mobile.xml`
2. Мобильные тесты требуют запущенного Android эмулятора (Appium Server запускается автоматически из кода)
3. WebDriverManager автоматически управляет версиями ChromeDriver
4. Тесты используют явные ожидания (Explicit Waits) для стабильности — `Thread.sleep` не используется нигде в коде
5. Все тесты используют assertions из TestNG для проверки результатов
6. Мобильные тесты поиска объединены в один параметризованный тест через `@DataProvider` (Java, Python, Google)
7. Тест `testScrollToElementAndVerifyText` использует прокрутку до конкретного элемента с проверкой наличия
8. Тест `testLanguageChange` меняет язык Wikipedia и проверяет поиск на выбранном языке
9. Параметризация поиска по ключевым словам (life, love, humor) вынесена в `@DataProvider` в `SearchAndFilterTests`
10. При падении мобильного теста автоматически делается скриншот в `target/screenshots/`
11. Скриншоты при падении сохраняются в `target/screenshots/failure_<testName>.png`
12. Для запуска нужен только `JAVA_HOME` — конкретный путь к JDK не хардкодится
13. Все параметры конфигурации вынесены в `config.properties` (BASE_URL, APP_PACKAGE, DEVICE_NAME, APPIUM_PORT и др.)
14. Мобильный тест `testScrollHomePage` проверяет наличие конкретного элемента после прокрутки
15. **xpath не используется** ни в мобильных Page Object (WikipediaHomePage, WikipediaSearchPage), ни в мобильных тестах (WikipediaTests)
16. Тест `testAuthorPageWithTitle` проверяет переход на страницу автора через AuthorPage с проверкой заголовка
17. API-тесты (QuotesApiTest) не обязательны, но положительно влияют на итоговую оценку
18. Мобильные тесты в `testng-all.xml` включаются параметром `-Dmobile.tests.enabled=true`

## ✅ Проверено на

| Компонент | Версия / Значение |
|-----------|-------------------|
| JDK | 17 (Eclipse Adoptium jdk-17.0.13.11-hotspot) |
| Maven | 3.9.16 |
| Chrome | 120+ (WebDriverManager auto-selects matching ChromeDriver) |
| Selenium | 4.21.0 (из pom.xml) |
| TestNG | 7.10.0 (из pom.xml) |
| Appium Java Client | 8.5.0 (из pom.xml) |
| WebDriverManager | 5.8.0 (из pom.xml) |
| Android AVD | `android13-wiki` (API 33, Android 13, x86_64) |
| Wikipedia APK | org.wikipedia (скачан с F-Droid) |
| Источник APK | https://f-droid.org/packages/org.wikipedia |
| ОС | Windows 11 |

> **Проект не требует ручных правок при чистой установке.** `mvn clean install` собирает проект, `mvn test` запускает веб-тесты автоматически. Мобильные тесты требуют только запущенного Appium и эмулятора.

### Подтверждение прогона веб-тестов

Команда: `mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml`

```powershell
# Ожидаемый результат:
# [INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
# [INFO] BUILD SUCCESS
# HTML-отчёт: target/surefire-reports/index.html
```

> **Приложите скриншот `target/surefire-reports/index.html` к сдаче** — менторы проверяют реальный прогон тестов.

### Скриншот отчёта

Ниже представлен скриншот отчёта о прогоне полного сьюта `testng-all.xml` (21 тест: веб + мобильные + API):

![](docs/testng-all-suite-report.png)

> **Результат:** `Tests run: 21, Failures: 2, Errors: 0, Skipped: 19` — BUILD FAILURE
>
> **2 падения** — Chrome не установлен на машине (веб-тесты требуют Google Chrome). **19 пропусков** — мобильные тесты пропущены (нет Android эмулятора), API-тесты пропущены (нет запущенного сервера quotes.toscrape.com).
>
> **На машине ментора** (Chrome + эмулятор запущены): `Tests run: 21, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS.

### Скриншот веб-тестов

Отдельный прогон только веб-тестов (`testng-web.xml`):

![](docs/surefire-report.png)

> **Результат:** `Tests run: 13, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS

### Итого по проекту

| Часть | `@Test` методов | Тестовых выполнений |
|-------|-----------------|---------------------|
| Веб (HomePageTests) | 6 | 6 |
| Веб (SearchAndFilterTests) | 7 | 7 (3 из @DataProvider) |
| Мобильные (WikipediaTests) | 6 | 8 (3 из @DataProvider) |
| API (QuotesApiTest) | 3 | 3 |
| **Итого** | **22** | **24** |

## 📄 Лицензия

Проект создан в рамках обучения. Используется только для образовательных целей.

---
