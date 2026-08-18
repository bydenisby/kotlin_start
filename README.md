# Spring Kotlin: первые тесты и debug из Docker

Учебный этап проекта по изучению Kotlin и Spring Boot.

На этом этапе добавлены первые тесты доступа к данным и возможность запускать тесты внутри Docker-контейнера с подключением внешнего Java-отладчика.

## Что изучается

- тестирование Spring Data JPA repository;
- аннотация `@DataJpaTest`;
- проверка работы с реальным PostgreSQL вместо embedded-базы;
- запуск отдельного теста через Gradle;
- подключение Java Debug Wire Protocol (JDWP) к тесту, запущенному в Docker;
- отладка теста через Java Debug Wire Protocol (JDWP).

## Текущая архитектура

```mermaid
flowchart LR
    Test[HelloRepositoryTest] --> Context[Spring test context]
    Context --> Repository[HelloRepository\nJpaRepository]
    Repository --> Entity[HelloEntity]
    Entity --> PostgreSQL[(PostgreSQL\nhello)]
    Liquibase[Liquibase] --> PostgreSQL
```

`HelloRepository` наследуется от `JpaRepository<HelloEntity, Long>`, а `HelloEntity` отображается на таблицу `hello`.

## Тест repository

Файл теста:

```text
app/src/test/kotlin/com.example.demo/repository/tests/HelloRepositoryTest.kt
```

Тест использует:

```kotlin
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
```

`@DataJpaTest` поднимает JPA-контекст для теста repository. Настройка `Replace.NONE` запрещает заменять PostgreSQL на embedded-базу.

Проверяемый сценарий:

1. найти запись с `id = 1`;
2. получить поле `message`;
3. убедиться, что значение равно `Hello Spring`.

## Запуск приложения и PostgreSQL

Из корня проекта запустите Docker Compose:

```bash
docker compose up --build
```

Compose поднимает:

- `postgres` на порту `5432`;
- `app` с Spring Boot и Gradle continuous build;
- порт `5005` для подключения Java-отладчика к JVM теста.

Миграции Liquibase создают таблицу `hello` и добавляют тестовую запись до запуска проверки repository.

## Запуск теста в Docker

Когда контейнеры запущены, выполните отдельный тест в контейнере `app`:

```bash
docker compose exec app \
  ./gradlew :app:test \
  --tests "com.example.demo.repository.tests.HelloRepositoryTest" \
  --no-daemon
```

Запустить все тесты:

```bash
docker compose exec app ./gradlew :app:test --no-daemon
```

Остановить контейнеры:

```bash
docker compose down
```

Удалить контейнеры вместе с данными PostgreSQL:

```bash
docker compose down -v
```

## Debug теста из Docker

Параметр `-PdebugTest` добавляет к JVM теста параметры JDWP:

```text
-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005
```

`suspend=y` означает, что тест остановится до подключения отладчика.

### 1. Запустить тест в debug-режиме

В терминале выполните:

```bash
docker compose exec app \
  ./gradlew :app:test \
  --tests "com.example.demo.repository.tests.HelloRepositoryTest" \
  -PdebugTest \
  --no-daemon
```

Терминал будет ждать подключения отладчика к порту `5005`.

### 2. Подключить Java-отладчик

Подключите совместимый Java-отладчик к адресу `localhost:5005`.

```text
localhost:5005
```

После подключения можно поставить breakpoint в `HelloRepositoryTest` или `HelloRepository` и продолжить выполнение теста.

### 3. Завершить debug-сессию

После завершения теста отключите Java-отладчик и завершите команду в терминале. Контейнеры можно остановить:

```bash
docker compose down
```

## База данных и конфигурация

Локальные параметры находятся в `app/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/appdb
    username: appuser
    password: apppassword

  jpa:
    hibernate:
      ddl-auto: validate
```

`ddl-auto: validate` означает, что Hibernate проверяет соответствие entity существующей схеме, но не создаёт и не изменяет таблицы. Схемой управляет Liquibase.

Внутри Docker Compose приложение использует адрес базы:

```text
jdbc:postgresql://postgres:5432/appdb
```

## Liquibase

Главный changelog находится в:

```text
app/src/main/resources/db/changelog/db.changelog-master.yaml
```

Текущие миграции:

- `V001_create_hello_table.yaml` создаёт таблицу `hello`;
- `V002_insert_test_data.yaml` добавляет запись `(1, 'Hello Spring')`.

История миграций хранится в `DATABASECHANGELOG` и `DATABASECHANGELOGLOCK`.

## Линтинг и форматирование

Проверка стиля:

```bash
./gradlew :app:lint
```

Автоматическое форматирование:

```bash
./gradlew :app:format
```

В Docker эти команды также можно запускать через контейнер `app`:

```bash
docker compose exec app ./gradlew :app:lint --no-daemon
docker compose exec app ./gradlew :app:format --no-daemon
```

## Зависимости

В проекте используются:

- Spring Boot Web;
- Spring Data JPA;
- PostgreSQL JDBC driver;
- Liquibase;
- Spring Boot DevTools;
- JUnit Jupiter;
- Spring Boot Test;
- Testcontainers dependencies для дальнейшего развития тестов.

## Структура тестовой части

```text
app/src/test/kotlin/
└── com.example.demo/repository/tests/
    └── HelloRepositoryTest.kt
```

