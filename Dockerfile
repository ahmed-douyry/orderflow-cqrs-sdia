FROM eclipse-temurin:21-jre-alpine
ARG MODULE
WORKDIR /app
COPY ${MODULE}/target/${MODULE}-1.0.0-SNAPSHOT.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xms32m -Xmx160m -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=48m -XX:ActiveProcessorCount=2 -Xss256k"
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
