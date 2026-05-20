FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml ../pom.xml
COPY student-common ../student-common
COPY user-service .
RUN mvn clean package -DskipTests -T 4

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/user-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
