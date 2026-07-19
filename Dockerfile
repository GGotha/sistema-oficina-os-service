FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY mvnw mvnw.cmd pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q -V -e -DskipTests dependency:go-offline || true
COPY src src
RUN ./mvnw -q -DskipTests package


FROM eclipse-temurin:21-jre
WORKDIR /app

ENV SPRING_PROFILES_ACTIVE=prod

ADD https://dtdg.co/latest-java-tracer /app/dd-java-agent.jar

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java \
  -XX:MaxRAMPercentage=75.0 \
  -javaagent:/app/dd-java-agent.jar \
  -Ddd.service=os-service \
  -Ddd.env=${DD_ENV:-prod} \
  -Ddd.version=${DD_VERSION:-1.0.0} \
  -Ddd.logs.injection=true \
  -Ddd.trace.sample.rate=1 \
  -jar /app/app.jar"]
