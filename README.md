# Spring Kotlin: JdbcTemplate

Учебный этап проекта по изучению Kotlin и Spring Boot.

На этом этапе приложение начало получать данные из PostgreSQL через Spring `JdbcTemplate`. Запрос проходит через MVC-слои `Controller → Service → Repository`, а результат базы преобразуется в Kotlin DTO.

## Что изучается

- подключение `spring-boot-starter-jdbc`;
- внедрение `JdbcTemplate` через конструктор;
- выполнение SQL-запроса из repository;
- преобразование строки ResultSet в DTO;
- передача DTO через Service и Controller;
- совместная работа JdbcTemplate, PostgreSQL и Liquibase.

## Поток запроса

```mermaid
flowchart LR
    Client[HTTP client] --> Controller[HelloController]
    Controller --> Service[HelloService]
    Service --> Repository[HelloRepository]
    Repository --> Jdbc[JdbcTemplate]
    Jdbc --> PostgreSQL[(PostgreSQL: hello)]
    PostgreSQL --> DTO[HelloDto]
    DTO --> Client
```

1. `HelloController` принимает `GET /hello`.
2. `HelloService` вызывает `repository.findFirst()`.
3. `HelloRepository` передаёт SQL-запрос в `JdbcTemplate`.
4. `JdbcTemplate` выполняет запрос в PostgreSQL.
5. Результат маппится в `HelloDto`.
6. Spring преобразует DTO в JSON-ответ.

## Реализация repository

```kotlin
@Repository
class HelloRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    fun findFirst(): HelloDto =
        jdbcTemplate.queryForObject(
            "SELECT id, message FROM hello LIMIT 1",
            { rs, _ -> HelloDto(rs.getLong("id"), rs.getString("message")) },
        ) ?: throw RuntimeException("No hello found")
}
```

В отличие от предыдущего этапа, repository больше не возвращает захардкоженную строку. Данные читаются из таблицы `hello`.

## DTO

```kotlin
data class HelloDto(
    val id: Long,
    val message: String,
)
```

DTO описывает данные, которые приложение отдаёт клиенту.

## Endpoint

Запрос:

```bash
curl http://localhost:8090/hello
```

Ответ для записи, добавленной миграцией Liquibase:

```json
{
  "id": 1,
  "message": "Hello Spring"
}
```

## Запуск через Docker Compose

Запустите приложение и PostgreSQL из корня проекта:

```bash
docker compose up --build
```

После запуска:

- приложение доступно на `http://localhost:8090`;
- PostgreSQL доступен на `localhost:5432`;
- приложение внутри Compose подключается к базе по адресу `jdbc:postgresql://postgres:5432/appdb`.

Остановить контейнеры:

```bash
docker compose down
```

Удалить контейнеры и volume с данными PostgreSQL:

```bash
docker compose down -v
```

Параметры базы:

- database: `appdb`;
- user: `appuser`;
- password: `apppassword`;
- host внутри Compose: `postgres`;
- порт: `5432`.

## Конфигурация Spring

Для локального запуска с PostgreSQL на хосте используется `app/src/main/resources/application.yml`:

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

В Docker Compose эти значения переопределяются переменными окружения, поэтому приложение использует имя сервиса `postgres`, а не `localhost`.

## Liquibase

Liquibase применяет миграции при запуске приложения:

1. `V001_create_hello_table.yaml` создаёт таблицу `hello` с колонками `id` и `message`.
2. `V002_insert_test_data.yaml` добавляет запись `(1, 'Hello Spring')`.

Главный changelog находится в:

```text
app/src/main/resources/db/changelog/db.changelog-master.yaml
```

История применённых changeset хранится в таблицах `DATABASECHANGELOG` и `DATABASECHANGELOGLOCK`.

Для повторного запуска миграций на чистой базе:

```bash
docker compose down -v
docker compose up --build
```

Применённые changeset не редактируют. Для изменения схемы создают новый changeset.

## Hot reload

Compose монтирует исходный код проекта в контейнер и запускает:

```text
./gradlew :app:bootRun
./gradlew :app:classes --continuous
```

После сохранения Kotlin-файла Gradle перекомпилирует классы, а Spring Boot DevTools перезапустит приложение.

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

## Зависимости

В `app/build.gradle.kts` подключены:

- `spring-boot-starter-web`;
- `spring-boot-starter-jdbc`;
- `liquibase-core`;
- PostgreSQL JDBC driver;
- Spring Boot DevTools.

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
│       │   ├── dto/HelloDto.kt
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
