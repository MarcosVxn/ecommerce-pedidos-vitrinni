# Build e execução do backend (usado pelo Render). Contexto: esta pasta.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Os testes rodam no CI (GitHub Actions); aqui só empacota.
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /app/target/ecommerce-pedidos-vitrinni-*.jar app.jar
USER app
EXPOSE 8080
# Limita a heap para caber nos 512 MB do plano gratuito do Render.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
