FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/plataforma-cartas/target/plataforma-cartas-*.jar /app/plataforma-cartas.jar
COPY --from=build /workspace/plugins/*.jar /app/plugins/
EXPOSE 8080
ENV CARTAS_PLUGINS_DIR=/app/plugins
ENTRYPOINT ["java", "-jar", "/app/plataforma-cartas.jar"]
