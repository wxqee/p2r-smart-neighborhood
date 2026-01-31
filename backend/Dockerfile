# Build Stage
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Copy settings for caching (optional, if we had one) or just rely on volume mapping in compose
COPY pom.xml .
# Go offline to cache dependencies
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests

# Run Stage
FROM tomcat:9.0-jdk17-temurin
# Remove default apps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy the WAR file to webapps/ROOT.war for root context
COPY --from=build /app/target/api.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
