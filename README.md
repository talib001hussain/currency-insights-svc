# Currency Insights Service

A microservice that provides exchange rate information and insights for corporate customers.

## Features

- **Authentication**: API key-based authentication for secure access
- **Caching**: Daily caching of exchange rates to reduce third-party API costs
- **Rate Limiting**: Protection against DOS attacks with configurable rate limits
- **Error Handling**: Standardized error responses with correlation IDs
- **Export Capabilities**: Export exchange rates in JSON, CSV, and TXT formats
- **Insights**: Currency strength analysis, volatility metrics, and recommendations
- **Logging**: Structured logging with correlation IDs for request tracing
- **Cloud-Ready**: Containerized with Docker and configurable via environment variables

## Authentication Approach

This service uses API key authentication for the following reasons:

1. **Simplicity**: Easy to implement and use for corporate clients
2. **Low Overhead**: Minimal performance impact compared to more complex schemes
3. **Stateless**: No session management required, making it suitable for microservices
4. **Revocable**: Keys can be easily revoked if compromised
5. **Granular Control**: Different keys can be assigned to different clients with different rate limits

## Building and Running

### Prerequisites

- Java 21 or later
- Maven 3.6 or later
- Docker (optional)

### Building the Application

```bash
mvn clean package
```

### Running Locally

```bash
java -jar target/currency-insights-svc-0.0.1-SNAPSHOT.jar
```

### Running with Docker

Build the Docker image:

```bash
docker build -t currency-insights-svc .
```

Run the Docker container:

```bash
docker run -p 8080:8080 currency-insights-svc
```

## Configuration

The application can be configured using environment variables:

| Environment Variable | Description | Default Value |
|----------------------|-------------|---------------|
| CURRENCY_API_KEYS | Comma-separated list of valid API keys | test-key-1,test-key-2 |
| CURRENCY_RATE_LIMIT | Maximum number of requests per window | 100 |
| CURRENCY_RATE_WINDOW_SECONDS | Rate limit window size in seconds | 60 |
| CURRENCY_CACHE_TTL_HOURS | Cache time-to-live in hours | 24 |
| CURRENCY_CACHE_REFRESH_CRON | Cron expression for cache refresh | 0 0 0 * * ? (midnight) |

Example:

```bash
# Linux/macOS
docker run -p 8080:8080 \
  -e CURRENCY_API_KEYS=prod-key-1,prod-key-2 \
  -e CURRENCY_RATE_LIMIT=50 \
  currency-insights-svc

# Windows (PowerShell)
docker run -p 8080:8080 `
  -e CURRENCY_API_KEYS=prod-key-1,prod-key-2 `
  -e CURRENCY_RATE_LIMIT=50 `
  currency-insights-svc

# Windows (Command Prompt) - all on one line
docker run -p 8080:8080 -e CURRENCY_API_KEYS=prod-key-1,prod-key-2 -e CURRENCY_RATE_LIMIT=50 currency-insights-svc
```

## API Endpoints

### Authentication

All API requests require an API key to be provided in the `X-API-Key` header.

### Supported Currencies
```
GET /api/rates/supported
```

Returns a list of supported currency codes.

### Latest Exchange Rates

```
GET /api/rates/latest/{baseCurrency}
```

Returns the latest exchange rates for the specified base currency.

### Export Exchange Rates

```
GET /api/rates/export/{baseCurrency}?format={format}
```

Exports the exchange rates for the specified base currency in the specified format (json, csv, txt).

### Currency Insights

```
GET /api/rates/insights/{baseCurrency}
```

Returns insights for the specified base currency, including:
- Top 3 strongest currencies
- Top 3 weakest currencies
- Average exchange rate
- Volatility index
- Currency stability score
- Recommendation

## Error Handling

All errors are returned with a standardized format:

```json
{
  "timestamp": "2025-10-29T15:04:05Z",
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "errorCode": "EXR_001",
  "message": "Human friendly message",
  "details": "Optional details for API consumer"
}
```

## Correlation IDs

For request tracing, a correlation ID is included in all responses. You can provide your own correlation ID in the `X-Correlation-ID` header, or one will be generated for you.

## Regarding test.bat/test.sh 
If for some reason the test.bat or test.sh files don't work as per the expectations, 
the unit tests and the coverage can be tested by right-clicking the src.main.test.java.com.sumerge.currency and choosing
Run 'Tests In'Currency" with Coverage Or running the tests files individually or running each unit test individually