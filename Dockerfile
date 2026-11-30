# Imagen de la aplicación: solo el entorno de ejecución de Java 21 y el .jar ya compilado por Maven
FROM eclipse-temurin:21-jre

WORKDIR /app
COPY target/gestor-tareas-*.jar app.jar

# Versión visible en la página y en /api/version (la define el pipeline)
ARG APP_VERSION=local
ENV APP_VERSION=${APP_VERSION}

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
