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
│       │   ├── web/
│       │   │   ├── HomePageTests.java        # Тесты главной страницы (6 тестов)
│       │   │   └── SearchAndFilterTests.java # Тесты поиска и фильтрации (7 тестов)
│       │   └── mobile/
│       │       └── WikipediaTests.java       # Тесты Wikipedia (9 тестов + DataProvider)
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
- **Google Chrome** (последняя версия) — WebDriverManager автоматически скачает нужный драйвер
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

```powershell
# Установка Appium через npm
npm install -g appium

# Проверка версии Appium
appium --version

# Установка драйвера UiAutomator2
appium driver install uiautomator2

# Запуск Appium Server (в отдельной консоли)
appium
```

### 4. Настройка Android эмулятора

```powershell
# Запуск Android эмулятора через Android Studio или adb
emulator -avd <your_avd_name>

# Проверка подключения эмулятора
adb devices
# Ожидаемый вывод:
# List of devices attached
# emulator-5554    device

# Wikipedia APK должен быть установлен на эмуляторе
# Скачать APK можно с официального источника:
#   - F-Droid (официальный репозиторий): https://f-droid.org/packages/org.wikipedia
#   - GitHub releases: https://github.com/wikimedia/apps-android-wikipedia/releases
# Установить на эмулятор:
adb install wikipedia.apk
```

## ▶️ Запуск веб-тестов

> **Важно:** `mvn test` запускает **только веб-тесты** (через конфигурацию в pom.xml). Мобильные тесты запускаются отдельной командой — для них нужен запущенный Appium Server и Android эмулятор.

### Через Maven:

```powershell
# Установите JAVA_HOME (укажите путь к вашей JDK)
$env:JAVA_HOME = "<путь_к_вашей_JDK>"

# Запуск всех веб-тестов (по умолчанию через pom.xml)
mvn test

# Проверка версии Maven и Java
mvn -v

# Запуск только веб-тестов
mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml

# Запуск конкретного теста
mvn test -Dtest=HomePageTests#testHomePageDisplaysQuotes
```

### Через IDE (IntelliJ IDEA):

1. Откройте `src/test/resources/testng-web.xml`
2. Нажмите правой кнопкой мыши → Run 'testng-web.xml'

### Доступные веб-тесты (13 тестов):

**HomePageTests (6 тестов):**

| № | Тест | Описание |
|---|------|----------|
| 1 | `testHomePageDisplaysQuotes` | Проверка отображения цитат на главной |
| 2 | `testHomePageDisplaysAuthors` | Проверка отображения авторов |
| 3 | `testHomePageDisplaysTags` | Проверка отображения тегов |
| 4 | `testNextPageNavigation` | Проверка навигации на следующую страницу |
| 5 | `testAuthorPageLoads` | Переход на страницу автора (Albert Einstein) |
| 6 | `testAuthorDescriptionDisplayed` | Проверка описания автора (Jane Austen) |

**SearchAndFilterTests (7 тестов, 1 параметризованный с @DataProvider):**

| № | Тест | Описание |
|---|------|----------|
| 7 | `testSearchByKeyword` | Параметризованный поиск: life, love, humor (3 теста через @DataProvider) |
| 8 | `testSearchWithEnterKey` | Поиск с нажатием Enter |
| 9 | `testFilterByTag` | Фильтрация по тегу "humor" |
| 10 | `testFilterByTagLife` | Фильтрация по тегу "life" |
| 11 | `testLoginPageOpensCorrectly` | Проверка перехода на страницу логина (URL + заголовок) |

## 📱 Запуск мобильных тестов

### Предварительные требования:
- Appium Server запущен на порту 4723
- Android эмулятор запущен и подключён (`adb devices` показывает `emulator-5554 device`)
- Приложение Wikipedia установлено на эмуляторе

### Запуск:

```powershell
# Установите JAVA_HOME (укажите путь к вашей JDK)
$env:JAVA_HOME = "<путь_к_вашей_JDK>"

# Запуск всех мобильных тестов
mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml

# Запуск конкретного теста
mvn test -Dtest=WikipediaTests#testWikipediaHomePageLoads
```

### Через IDE (IntelliJ IDEA):

1. Откройте `src/test/resources/testng-mobile.xml`
2. Нажмите правой кнопкой мыши → Run 'testng-mobile.xml'

### Доступные мобильные тесты (9 тестов):

| № | Тест | Описание |
|---|------|----------|
| 1 | `testWikipediaHomePageLoads` | Проверка загрузки главного экрана |
| 2 | `testSearchAndOpenArticle` | Поиск статьи "Java" и проверка заголовка |
| 3 | `testSearchPythonArticle` | Поиск статьи "Python" и проверка заголовка |
| 4 | `testScrollHomePage` | Прокрутка главной страницы с ожиданием контента |
| 5 | `testArticleTitleCheck` | Проверка заголовка открытой статьи (самостоятельный тест) |
| 6 | `testScrollToElement` | Прокрутка до конкретного элемента "Featured article" с проверкой |
| 7 | `testLanguageChange` | Смена языка на русский, поиск "Космос", проверка результата |
| 8 | `testSearchGoogleArticle` | Поиск статьи "Google" и проверка заголовка |
| 9 | `testSearchWithDataProvider` | Параметризованный поиск через @DataProvider (5 запросов) |

### Типовая ошибка: тест падает на WikipediaHomePage

**Проблема:** Тест `testWikipediaHomePageLoads` падает с ошибкой — приложение открывается, но тест не видит главный экран.

**Причина:** Приложение показывает экран onboarding (приветствие) или требует логина.

**Решение:**
1. Сбросить данные приложения на эмуляторе:
   ```powershell
   adb shell pm clear org.wikipedia
   ```
2. Запустить приложение вручную на эмуляторе, пройти onboarding (если есть)
3. Убедиться, что на экране виден поиск (`search_container_search`) и список статей
4. Перезапустить тесты

### Скриншоты при падении

При падении любого мобильного теста автоматически делается скриншот и сохраняется в `target/screenshots/failure_<testName>.png`.

## 📊 Запуск всех тестов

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

Пример строки из HTML-отчёта:
```
Tests: 13, Failures: 0, Errors: 0, Skipped: 0
```

> Для всех тестов (веб + мобильные): `Tests: 22, Failures: 0, Errors: 0, Skipped: 0`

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

Мобильные тесты используют следующие capabilities (читаются из `config.properties`):

```java
UiAutomator2Options options = new UiAutomator2Options()
    .setDeviceName("Android Emulator")
    .setPlatformName("Android")
    .setPlatformVersion("13")
    .setAppPackage("org.wikipedia")
    .setAppActivity(".main.MainActivity")
    .setAutomationName("UiAutomator2")
    .setNoReset(false)           // Не сбрасывать приложение между запусками
    .setNewCommandTimeout(Duration.ofSeconds(120))
    .setAutoGrantPermissions(true);
```

Appium Server автоматически запускается из кода тестов на порту `4723`.

### Источник APK

APK Wikipedia можно скачать с:
- **F-Droid** (официальный репозиторий): https://f-droid.org/packages/org.wikipedia
- **GitHub releases** (официальный репозиторий Wikimedia): https://github.com/wikimedia/apps-android-wikipedia/releases

После скачивания установить на эмулятор:
```powershell
adb install wikipedia.apk
```

## 📝 Примечания

1. `mvn test` запускает **только веб-тесты** (через конфигурацию в pom.xml). Мобильные тесты запускаются отдельной командой через `testng-mobile.xml`
2. Мобильные тесты требуют запущенного Appium Server и Android эмулятора
3. WebDriverManager автоматически управляет версиями ChromeDriver
4. Тесты используют явные ожидания (Explicit Waits) для стабильности — `Thread.sleep` не используется
5. Все тесты используют assertions из TestNG для проверки результатов
6. Мобильные тесты поиска используют `@DataProvider` для параметризации
7. Тест `testScrollToElement` использует прокрутку до конкретного элемента с проверкой наличия
8. Тест `testLanguageChange` меняет язык Wikipedia и проверяет поиск на выбранном языке
9. Параметризация поиска по ключевым словам (life, love, humor) вынесена в `@DataProvider` в `SearchAndFilterTests`
10. При падении мобильного теста автоматически делается скриншот в `target/screenshots/`
11. Переход по ссылке Login проверяет URL и заголовок страницы
12. Скриншоты при падении сохраняются в `target/screenshots/failure_<testName>.png`
13. Для запуска нужен только `JAVA_HOME` — конкретный путь к JDK не хардкодится

## 📄 Лицензия

Проект создан в рамках обучения. Используется только для образовательных целей.

---
