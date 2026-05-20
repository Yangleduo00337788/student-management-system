FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml ../pom.xml
COPY student-common ../student-common
COPY gateway-service .
RUN apk add --no-cache maven && mvn clean package -DskipTests -T 4

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/gateway-service-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
