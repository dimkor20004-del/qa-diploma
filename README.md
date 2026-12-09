\# Дипломный проект по автоматизации тестирования



Проект автоматизации тестирования веб-сервиса «aqa-shop» — приложения для покупки туров, которое взаимодействует с СУБД (MySQL / PostgreSQL) и эмулятором банковских сервисов (Payment Gate / Credit Gate).



В рамках проекта реализованы UI-автотесты на Selenide, проверки состояния базы данных через JDBC, отчётность в Allure. Тесты покрывают позитивные сценарии покупки тура и оформления кредита, а также негативные сценарии: отказ банка, валидацию полей форм «Оплата» и «Кредит».



\## Начало работы



Для запуска проекта на локальном ПК необходимо склонировать репозиторий, развернуть окружение через Docker Compose, запустить тестируемое приложение и выполнить тесты.



\### Предварительные требования



На компьютере должны быть установлены:



\- \*\*JDK 11\*\* (Temurin / OpenJDK) — \[скачать](https://adoptium.net/temurin/releases/?version=11)

\- \*\*Docker Desktop\*\* — \[скачать](https://www.docker.com/products/docker-desktop/)

\- \*\*Git\*\* — \[скачать](https://git-scm.com/download/win)

\- \*\*Google Chrome\*\* — \[скачать](https://www.google.com/chrome/)

\- \*\*IntelliJ IDEA\*\* (или любая другая IDE для Java) — \[скачать](https://www.jetbrains.com/idea/download/)

\- \*\*DBeaver\*\* (клиент СУБД, для ручной проверки данных) — \[скачать](https://dbeaver.io/download/)



Проверить установку Java и Git можно командами:



&#x20;   java -version

&#x20;   git --version



\### Установка и запуск



1\. \*\*Склонировать репозиторий:\*\*



&#x20;      git clone https://github.com/dimkor20004-del/qa-diploma.git

&#x20;      cd qa-diploma



2\. \*\*Запустить контейнеры (MySQL, PostgreSQL, эмулятор банка):\*\*



&#x20;      docker compose up -d



&#x20;  Дождитесь, пока три контейнера перейдут в статус Up:



&#x20;      docker ps



&#x20;  Должны быть видны:

&#x20;  - diploma-mysql-1 (порт 3306)

&#x20;  - diploma-postgres-1 (порт 5432)

&#x20;  - diploma-node-app-1 (порт 9999)



3\. \*\*Запустить тестируемое приложение (aqa-shop.jar)\*\* — в отдельном окне терминала:



&#x20;  Для MySQL (по умолчанию):



&#x20;      java -jar aqa-shop.jar



&#x20;  Для PostgreSQL:



&#x20;      java "-Dspring.datasource.url=jdbc:postgresql://localhost:5432/app" -jar aqa-shop.jar



&#x20;  Приложение будет доступно по адресу: \[http://localhost:8080](http://localhost:8080).



4\. \*\*Запустить автотесты\*\* (в отдельном окне терминала):



&#x20;  Для MySQL (по умолчанию):



&#x20;      ./gradlew test



&#x20;  Для PostgreSQL:



&#x20;      ./gradlew test -Ddb.url=jdbc:postgresql://localhost:5432/app



&#x20;  На Windows используйте gradlew.bat:



&#x20;      gradlew.bat test



5\. \*\*Сформировать и открыть отчёт Allure:\*\*



&#x20;      ./gradlew allureServe



&#x20;  На Windows:



&#x20;      gradlew.bat allureServe



\### Остановка окружения



После завершения работы остановить контейнеры:



&#x20;   docker compose down



Данные в БД сохраняются между перезапусками благодаря Docker volume. Чтобы удалить их полностью, выполните docker compose down -v.



\## Структура проекта



&#x20;   qa-diploma/

&#x20;   ├── docs/                       # Проектная документация

&#x20;   │   ├── Plan.md                 # План автоматизации тестирования

&#x20;   │   ├── Report.md               # Отчёт по итогам тестирования

&#x20;   │   └── Summary.md              # Отчёт по итогам автоматизации

&#x20;   ├── gate-simulator/             # Эмулятор банковских сервисов (Node.js)

&#x20;   ├── src/test/java/ru/netology/diploma/

&#x20;   │   ├── pages/                  # Page Object-классы

&#x20;   │   ├── data/                   # Тестовые данные

&#x20;   │   ├── db/                     # Работа с БД (JDBC)

&#x20;   │   └── tests/                  # UI-тесты

&#x20;   ├── application.properties      # Настройки приложения

&#x20;   ├── build.gradle                # Конфигурация Gradle

&#x20;   ├── docker-compose.yml          # Описание контейнеров (MySQL, PostgreSQL, эмулятор)

&#x20;   └── README.md                   # Этот файл



\## Документация



\- \[План автоматизации тестирования](docs/Plan.md) — перечень сценариев, инструменты, риски, оценка

\- \[Отчёт по итогам тестирования](docs/Report.md) — результаты прогона тестов, найденные дефекты

\- \[Отчёт по итогам автоматизации](docs/Summary.md) — что запланировано и что реализовано



\## Тестовые данные



Карты, эмулирующие ответы банка:



| Номер карты | Ответ эмулятора |

|-------------|-----------------|

| 4444 4444 4444 4441 | APPROVED (успешная оплата / кредит) |

| 4444 4444 4444 4442 | DECLINED (отказ банка) |

| 5555 5555 5555 5555 | HTTP 400 (карта не найдена) |



\## Полезные команды



| Действие | Команда |

|----------|---------|

| Запустить контейнеры | docker compose up -d |

| Проверить статус контейнеров | docker ps |

| Посмотреть логи эмулятора | docker compose logs node-app |

| Остановить контейнеры | docker compose down |

| Запустить тесты (MySQL) | ./gradlew test |

| Запустить тесты (PostgreSQL) | ./gradlew test -Ddb.url=jdbc:postgresql://localhost:5432/app |

| Сформировать Allure-отчёт | ./gradlew allureServe |



\## Лицензия



Учебный проект в рамках курса «Инженер по автоматизации тестирования» (Нетология). Не предназначен для коммерческого использования.

