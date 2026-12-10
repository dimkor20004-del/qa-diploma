# Дипломный проект по автоматизации тестирования

Проект автоматизации тестирования веб-сервиса «aqa-shop» — приложения для покупки туров, которое взаимодействует с СУБД (MySQL / PostgreSQL) и эмулятором банковских сервисов (Payment Gate / Credit Gate).

В рамках проекта реализованы UI-автотесты на Selenide, проверки состояния базы данных через JDBC, отчётность в Allure. Тесты покрывают позитивные сценарии покупки тура и оформления кредита, а также негативные сценарии: отказ банка, валидацию полей формы оплаты.

**Результаты:** 16 автотестов, 12 успешных, 4 неуспешных. Все падения — задокументированные дефекты приложения (см. раздел «Найденные баги»), а не ошибки тестов. Прогон на двух СУБД — MySQL 8.0 и PostgreSQL 12 — показал идентичные результаты.

## Начало работы

Для запуска проекта на локальном ПК необходимо склонировать репозиторий, развернуть окружение через Docker Compose, запустить тестируемое приложение и выполнить тесты.

### Предварительные требования

На компьютере должны быть установлены:

- **JDK 17** (Temurin / OpenJDK) — [скачать](https://adoptium.net/temurin/releases/?version=17)
- **Docker Desktop** — [скачать](https://www.docker.com/products/docker-desktop/)
- **Git** — [скачать](https://git-scm.com/download/win)
- **Google Chrome** — [скачать](https://www.google.com/chrome/)
- **IntelliJ IDEA** (или любая другая IDE для Java) — [скачать](https://www.jetbrains.com/idea/download/)
- **DBeaver** (клиент СУБД, для ручной проверки данных) — [скачать](https://dbeaver.io/download/)

Проверить установку Java и Git можно командами:

    java -version
    git --version

### Установка и запуск

1. **Склонировать репозиторий:**

       git clone https://github.com/dimkor20004-del/qa-diploma.git
       cd qa-diploma

2. **Запустить контейнеры (MySQL, PostgreSQL, эмулятор банка):**

       docker compose up -d

   Дождитесь, пока три контейнера перейдут в статус Up:

       docker ps

   Должны быть видны:
   - `diploma-mysql-1` (порт 3306)
   - `diploma-postgres-1` (порт 5432)
   - `diploma-node-app-1` (порт 9999)

3. **Запустить тестируемое приложение (`aqa-shop.jar`)** — в отдельном окне терминала:

   Для MySQL (по умолчанию):

       java -jar aqa-shop.jar

   Для PostgreSQL:

       java "-Dspring.datasource.url=jdbc:postgresql://localhost:5432/app" -jar aqa-shop.jar

   Приложение будет доступно по адресу: [http://localhost:8080](http://localhost:8080).

4. **Запустить автотесты** (в отдельном окне терминала):

   Для MySQL (по умолчанию):

       .\gradlew.bat test

   Для PostgreSQL:

       .\gradlew.bat test "-Ddb.url=jdbc:postgresql://localhost:5432/app"

5. **Сформировать и открыть отчёт Allure:**

       .\gradlew.bat allureServe

   Отчёт откроется в браузере на случайном свободном порту — адрес появится в консоли.

### Остановка окружения

После завершения работы остановить контейнеры:

    docker compose down

> Данные в БД сохраняются между перезапусками благодаря Docker volume. Чтобы удалить их полностью, выполните `docker compose down -v`.

## Структура проекта

    qa-diploma/
    ├── docs/                       # Проектная документация
    │   ├── Plan.md                 # План автоматизации тестирования
    │   ├── Report.md               # Отчёт по итогам тестирования
    │   └── Summary.md              # Отчёт по итогам автоматизации
    ├── gate-simulator/             # Эмулятор банковских сервисов (Node.js)
    ├── src/test/java/ru/netology/diploma/
    │   ├── pages/                  # Page Object-классы
    │   ├── data/                   # Тестовые данные
    │   ├── db/                     # Работа с БД (JDBC)
    │   └── tests/                  # UI-тесты
    ├── application.properties      # Настройки приложения
    ├── build.gradle                # Конфигурация Gradle
    ├── docker-compose.yml          # Описание контейнеров (MySQL, PostgreSQL, эмулятор)
    └── README.md                   # Этот файл

## Документация

- [План автоматизации тестирования](docs/Plan.md) — перечень сценариев, инструменты, риски, оценка
- [Отчёт по итогам тестирования](docs/Report.md) — результаты прогона тестов, найденные дефекты
- [Отчёт по итогам автоматизации](docs/Summary.md) — что запланировано и что реализовано

## Тестовые данные

Карты, эмулирующие ответы банка:

| Номер карты | Ответ эмулятора |
|-------------|-----------------|
| 4444 4444 4444 4441 | APPROVED (успешная оплата / кредит) |
| 4444 4444 4444 4442 | DECLINED (отказ банка) |
| 5555 5555 5555 5555 | HTTP 400 (карта не найдена) |

## Найденные баги

- [Issue #1 — приложение принимает месяц `00`](https://github.com/dimkor20004-del/qa-diploma/issues/1)
- [Issue #2 — приложение принимает кириллицу в поле «Владелец»](https://github.com/dimkor20004-del/qa-diploma/issues/2)
- [Issue #3 — «Успешно» при отказе банка (DECLINED)](https://github.com/dimkor20004-del/qa-diploma/issues/3)

## Состав автотестов

| Класс | Тестов | Что проверяет |
|-------|:---:|---------------|
| `PaymentTest` | 2 | Оплата: APPROVED и DECLINED |
| `CreditTest` | 2 | Кредит: APPROVED и DECLINED |
| `ValidationTest` | 12 | Валидация полей формы оплаты (10 — успешные, 2 — баги) |

## Полезные команды

| Действие | Команда |
|----------|---------|
| Запустить контейнеры | `docker compose up -d` |
| Проверить статус контейнеров | `docker ps` |
| Посмотреть логи эмулятора | `docker compose logs node-app` |
| Остановить контейнеры | `docker compose down` |
| Запустить тесты (MySQL) | `.\gradlew.bat test` |
| Запустить тесты (PostgreSQL) | `.\gradlew.bat test "-Ddb.url=jdbc:postgresql://localhost:5432/app"` |
| Сформировать Allure-отчёт | `.\gradlew.bat allureServe` |

## Лицензия

Учебный проект в рамках курса «Инженер по тестированию» (Нетология). Не предназначен для коммерческого использования.
