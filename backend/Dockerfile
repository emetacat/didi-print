FROM eclipse-temurin:25-jdk-jammy
WORKDIR /app
ARG JAR_FILE=target/didi-print-backend.jar
COPY ${JAR_FILE} app.jar
ENV JAVA_OPTS=""
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
