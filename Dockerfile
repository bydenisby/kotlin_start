FROM eclipse-temurin:21-jdk AS builder
WORKDIR /workspace

COPY gradlew gradlew
COPY gradle gradle
COPY settings.gradle.kts settings.gradle.kts
COPY gradle.properties gradle.properties
COPY app app

RUN chmod +x ./gradlew && ./gradlew :app:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /workspace/app/build/libs/ /tmp/libs/
RUN set -eux; \
	appJar="$(ls /tmp/libs/*.jar | grep -v -- '-plain.jar' | head -n1)"; \
	cp "$appJar" /app/app.jar; \
	rm -rf /tmp/libs

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
