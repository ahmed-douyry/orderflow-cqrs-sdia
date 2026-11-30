FROM eclipse-temurin:21-jre-alpine
ARG MODULE
# RocksDB, utilisé par Kafka Streams, charge une bibliothèque native C++.
RUN if [ "$MODULE" = "analytics-service" ]; then apk add --no-cache libstdc++; fi
WORKDIR /app
COPY ${MODULE}/target/${MODULE}-1.0.0-SNAPSHOT.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xms32m -Xmx128m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=24m -XX:ActiveProcessorCount=2 -Xss256k -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
