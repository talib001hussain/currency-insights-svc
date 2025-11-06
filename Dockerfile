

FROM maven:3.9-eclipse-temurin-21-alpine as build
WORKDIR /workspace/app

# Copy pom.xml
COPY pom.xml .

# Build dependencies (this layer will be cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src src

# Build the application
RUN mvn package -DskipTests
RUN mkdir -p target/dependency && (cd target/dependency; jar -xf ../*.jar)

# Production stage
FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp

# Copy application from build stage
ARG DEPENDENCY=/workspace/app/target/dependency
COPY --from=build ${DEPENDENCY}/BOOT-INF/lib /app/lib
COPY --from=build ${DEPENDENCY}/META-INF /app/META-INF
COPY --from=build ${DEPENDENCY}/BOOT-INF/classes /app

# Set environment variables (can be overridden at runtime)
ENV CURRENCY_API_KEYS=test-key-1,test-key-2
ENV CURRENCY_RATE_LIMIT=100
ENV CURRENCY_RATE_WINDOW_SECONDS=60
ENV CURRENCY_CACHE_TTL_HOURS=24
ENV CURRENCY_CACHE_REFRESH_CRON="0 0 0 * * ?"

# Run the application
ENTRYPOINT ["java", "-cp", "app:app/lib/*", "com.sumerge.currency.CurrencyInsightsSvcApplication"]

# Expose the application port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
