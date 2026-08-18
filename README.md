# Spring Kotlin: Liquibase migrations

Учебный этап проекта по изучению Kotlin и Spring Boot.

На этом этапе к приложению добавлены PostgreSQL, Spring Data JPA и Liquibase. Схема базы данных теперь создаётся и изменяется версионируемыми changelog-файлами при запуске Spring Boot-приложения.

## Что изучается

- подключение PostgreSQL к Spring Boot;
- автоматический запуск Liquibase при старте приложения;
- changelog и changeset;
- последовательное применение миграций;
- хранение истории применённых миграций;
- базовая подготовка к работе с JPA и данными из базы.

## Архитектура


Liquibase запускается вместе с приложением и применяет только те changeset, которых ещё нет в базе данных.

## Конфигурация базы данных

Локальная конфигурация находится в `app/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/appdb
    username: appuser
    password: apppassword

  liquibase:
    enabled: true
    change-log: classpath:db/changelog/db.changelog-master.yaml
```

В Docker Compose приложение получает настройки через переменные окружения и подключается к PostgreSQL по имени сервиса `postgres`:

```text
jdbc:postgresql://postgres:5432/appdb
```

## Миграции Liquibase

Главный файл миграций:

```text
app/src/main/resources/db/changelog/db.changelog-master.yaml
```

Он подключает миграции в следующем порядке:

1. `V001_create_hello_table.yaml` создаёт таблицу `hello` с полями `id` и `message`.
2. `V002_insert_test_data.yaml` добавляет запись с сообщением `Hello Spring`.

Liquibase создаёт служебные таблицы `DATABASECHANGELOG` и `DATABASECHANGELOGLOCK`, в которых хранит историю changeset и блокировку выполнения миграций.

Чтобы повторно применить миграцию в чистой базе, удалите volume PostgreSQL:

```bash
docker compose down -v
docker compose up --build
```

В рабочей базе уже применённые changeset не редактируют. Для изменения схемы добавляют новый changeset.

## Запуск через Docker Compose

Запустите приложение и PostgreSQL из корня проекта:

```bash
docker compose up --build
```

После запуска:

- приложение доступно на `http://localhost:8090`;
- PostgreSQL доступен на `localhost:5432`;
- Liquibase применяет миграции после готовности PostgreSQL.

Проверка endpoint:

```bash
curl http://localhost:8090/hello
```

Остановить контейнеры:

```bash
docker compose down
```

Удалить контейнеры вместе с данными базы:

```bash
docker compose down -v
```

### Параметры PostgreSQL

- database: `appdb`;
- user: `appuser`;
- password: `apppassword`;
- host внутри Compose: `postgres`;
- порт: `5432`.

## Hot reload

Контейнер приложения монтирует исходный код проекта и запускает:

```text
./gradlew :app:bootRun
./gradlew :app:classes --continuous
```

После сохранения Kotlin-файла Gradle перекомпилирует классы, а Spring Boot DevTools перезапустит приложение.

Изменение Liquibase-файлов не является заменой миграции: для изменения схемы нужно создать новый changeset и перезапустить приложение.

## Зависимости

В `app/build.gradle.kts` подключены:

- `spring-boot-starter-web`;
- `spring-boot-starter-data-jpa`;
- `liquibase-core`;
- PostgreSQL JDBC driver;
- Spring Boot DevTools.

## Линтинг и форматирование

Проверка стиля:

```bash
./gradlew :app:lint
```

Автоматическое форматирование:

```bash
./gradlew :app:format
```

В VS Code форматирование Kotlin-файлов выполняется при сохранении.

## Dockerfile

`Dockerfile` использует multi-stage build:

1. В JDK-образе Eclipse Temurin 21 выполняется `:app:bootJar`.
2. В финальный JRE-образ копируется собранный JAR.
3. Приложение запускается на порту `8080` внутри контейнера.

## Структура проекта

```text
.
├── Dockerfile
├── docker-compose.yml
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/com.example.demo/
│       │   ├── DemoApplication.kt
│       │   ├── controller/HelloController.kt
│       │   ├── service/HelloService.kt
│       │   └── repository/HelloRepository.kt
│       └── main/resources/
│           ├── application.yml
│           └── db/changelog/
│               ├── db.changelog-master.yaml
│               ├── V001_create_hello_table.yaml
│               └── V002_insert_test_data.yaml
├── gradle/
└── gradlew
```