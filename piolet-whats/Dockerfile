
# ==========================================
# ETAPE 1 : Construction Java 17
# ==========================================
FROM eclipse-temurin:17-jdk AS build

WORKDIR /app

# Copier le POM parent
COPY pom.xml ./pom.xml

# Copier Maven Wrapper du module
COPY piolet-whats/mvnw ./mvnw
COPY piolet-whats/.mvn ./.mvn

# Copier le POM du module
COPY piolet-whats/pom.xml ./piolet-whats/pom.xml

# Copier les sources
COPY piolet-whats/src ./piolet-whats/src

# Construire le projet
RUN chmod +x ./mvnw && \
    ./mvnw -B -f piolet-whats/pom.xml clean package -DskipTests


# ==========================================
# ETAPE 2 : Image d'exécution
# ==========================================
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/piolet-whats/target/*.jar app.jar

ENV PORT=8080

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
