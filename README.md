# Spring Kotlin: MVC и IoC Container

Учебный этап проекта по изучению Kotlin и Spring Boot.

На этом этапе реализовано небольшое приложение с архитектурой MVC и показано, как Spring IoC Container создает объекты приложения и связывает их через dependency injection.

## Что изучается

- структура Spring Boot-приложения на Kotlin;
- разделение ответственности между Controller, Service и Repository;
- работа Spring IoC Container;
- constructor injection;
- аннотации `@RestController`, `@Service` и `@Repository`;
- обработка HTTP GET-запроса.

## Архитектура

Запрос проходит через слои приложения:

1. `HelloController` принимает запрос `GET /hello`.
2. `HelloService` содержит прикладную логику и вызывает repository.
3. `HelloRepository` возвращает сообщение.
4. Контроллер отправляет строку в HTTP-ответе.

## IoC и Dependency Injection

Вместо ручного создания зависимостей:

```kotlin
val repository = HelloRepository()
val service = HelloService(repository)
val controller = HelloController(service)
```

зависимости объявляются в конструкторах классов:

```kotlin
@Service
class HelloService(
    private val repository: HelloRepository,
)
```

Spring сканирует компоненты приложения, создает их в IoC Container и передает `HelloRepository` в `HelloService`, а `HelloService` в `HelloController`.

Такой подход уменьшает связанность между классами и упрощает замену зависимостей и тестирование.

## Запуск

Требуется JDK 21. Используйте Gradle Wrapper из корня проекта:

```bash
./gradlew :app:bootRun
```

После запуска приложение доступно по адресу `http://localhost:8080`.

## Проверка endpoint

```bash
curl http://localhost:8080/hello
```

Ответ:

```text
Hello, World!
```

## Тесты и форматирование

```bash
./gradlew :app:test
./gradlew :app:lint
./gradlew :app:format
```

## Структура кода

```text
app/src/main/kotlin/com.example.demo/
├── DemoApplication.kt
├── controller/HelloController.kt
├── service/HelloService.kt
└── repository/HelloRepository.kt
```
