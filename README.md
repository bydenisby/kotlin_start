# Spring Kotlin: Docker Compose и инструменты разработки

Учебный этап проекта по изучению Kotlin и Spring Boot.

В этом этапе сохранено MVC-приложение из предыдущего шага и добавлена инфраструктура разработки: Docker Compose, hot reload, настройки форматирования и линтинга. PostgreSQL добавлен в Compose как подготовленная инфраструктура, но приложение пока не подключено к базе данных.

## Что изучается

- запуск Spring Boot-приложения в Docker-контейнере;
- Docker Compose и взаимодействие нескольких сервисов;
- hot reload с помощью Spring Boot DevTools и Gradle continuous build;
- автоматическое форматирование Kotlin-кода;
- проверка стиля с помощью ktlint;
- подготовка PostgreSQL к следующему этапу.

## Архитектура приложения

```mermaid
flowchart LR
    Client[HTTP client] --> App[Spring Boot app\ncontainer :8090]
    App --> Controller[HelloController]
    Controller --> Service[HelloService]
    Service --> Repository[HelloRepository]
    Repository --> Response["Hello, World!"]
    Postgres[(PostgreSQL\n:5432)] -. подготовлен\nне подключен .- App
```

Текущий HTTP-запрос проходит по цепочке:

1. `HelloController` принимает `GET /hello`.
2. `HelloService` вызывает `HelloRepository`.
3. `HelloRepository` возвращает `Hello, World!`.
4. Контроллер отправляет сообщение в HTTP-ответе.

## Запуск через Docker Compose

Запустите приложение и PostgreSQL из корня проекта:

```bash
docker compose up --build
```

После запуска приложение доступно по адресу `http://localhost:8090`.

Проверка endpoint:

```bash
curl http://localhost:8090/hello
```

Ответ:

```text
Hello, World!
```

Остановить и удалить контейнеры:

```bash
docker compose down
```

Чтобы удалить также сохраненные данные PostgreSQL:

```bash
docker compose down -v
```

### Сервисы Compose

| Сервис | Назначение | Порт хоста |
| --- | --- | --- |
| `app` | Spring Boot и Gradle continuous build | `8090` |
| `postgres` | PostgreSQL 16 для следующего этапа | `5432` |

Параметры подготовленной базы:

- database: `appdb`;
- user: `appuser`;
- password: `apppassword`.

Эти параметры используются контейнером Compose, но приложение пока не выполняет запросы к PostgreSQL.

## Hot reload

В контейнер приложения монтируется корень проекта. Compose запускает одновременно:

- `./gradlew :app:bootRun`;
- `./gradlew :app:classes --continuous`.

После изменения Kotlin-файла Gradle перекомпилирует классы, а Spring Boot DevTools перезапускает приложение. Обычно достаточно сохранить файл и повторить запрос к endpoint.

## Линтинг и форматирование

В проекте настроен `ktlint`:

```bash
./gradlew :app:lint
```

Автоматическое форматирование:

```bash
./gradlew :app:format
```

В настройках VS Code форматирование выполняется при сохранении Kotlin-файлов. Для этого используются `.vscode/settings.json` и команда `:app:format`.

## Dockerfile

`Dockerfile` использует multi-stage build:

1. В builder-образе Eclipse Temurin JDK 21 выполняется `:app:bootJar`.
2. В финальный образ Eclipse Temurin JRE 21 копируется только собранный JAR.
3. Приложение запускается на порту `8080` внутри контейнера.

## PostgreSQL: текущий статус

PostgreSQL пока не является частью работающей бизнес-логики приложения. На этом этапе отсутствуют:

- JDBC-драйвер PostgreSQL в зависимостях;
- настройки Spring DataSource;
- миграции схемы;
- repository, работающие с базой.

Следующий шаг: подключить PostgreSQL к Spring Boot и заменить временный `HelloRepository` на repository с доступом к данным.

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
│       └── main/resources/application.yml
├── gradle/
└── gradlew
```
