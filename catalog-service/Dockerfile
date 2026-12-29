FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN adduser -S app
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER app
ENTRYPOINT ["java","-jar","app.jar"]
