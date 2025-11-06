# Currency Insights Service API Documentation

This document provides detailed information about the Currency Insights Service API endpoints, request/response formats, and error codes.

## Authentication

All API requests must include an API key in the `X-API-Key` header:

```
X-API-Key: your-api-key
```

If the API key is missing or invalid, the API will return a 401 Unauthorized response.

## Correlation IDs

For request tracing, you can include a correlation ID in the `X-Correlation-ID` header:

```
X-Correlation-ID: your-correlation-id
```

If not provided, a correlation ID will be generated for you and included in the response headers.

## Rate Limiting

API requests are rate-limited based on the API key. The default limit is 100 requests per minute, but this can be configured.

If the rate limit is exceeded, the API will return a 429 Too Many Requests response.

## API Endpoints

### Get Supported Currencies

Returns a list of supported currency codes.

**Endpoint:** `GET /api/rates/supported`

**Response:**

```json
[
  "USD",
  "EUR",
  "GBP",
  "JPY",
  "CHF",
  "CAD",
  "AUD",
  "NZD"
]
```

### Get Latest Exchange Rates

Returns the latest exchange rates for the specified base currency.

**Endpoint:** `GET /api/rates/latest/{baseCurrency}`

**Parameters:**
- `baseCurrency` (path parameter): The base currency code (e.g., "USD", "EUR")

**Response:**

```json
{
  "base": "USD",
  "date": "2023-05-15",
  "rates": {
    "EUR": 0.92,
    "GBP": 0.79,
    "JPY": 109.5,
    "CHF": 0.91,
    "CAD": 1.35,
    "AUD": 1.48,
    "NZD": 1.59
  }
}
```

### Export Exchange Rates

Exports the exchange rates for the specified base currency in the specified format.

**Endpoint:** `GET /api/rates/export/{baseCurrency}`

**Parameters:**
- `baseCurrency` (path parameter): The base currency code (e.g., "USD", "EUR")
- `format` (query parameter, optional): The export format (json, csv, txt). Default: txt

**Response:**

For JSON format:
```json
{
  "EUR": 0.92,
  "GBP": 0.79,
  "JPY": 109.5,
  "CHF": 0.91,
  "CAD": 1.35,
  "AUD": 1.48,
  "NZD": 1.59
}
```

For CSV format:
```
Currency,Rate
EUR,0.92
GBP,0.79
JPY,109.5
CHF,0.91
CAD,1.35
AUD,1.48
NZD,1.59
```

For TXT format:
```
EUR: 0.92
GBP: 0.79
JPY: 109.5
CHF: 0.91
CAD: 1.35
AUD: 1.48
NZD: 1.59
```

### Get Currency Insights

Returns insights for the specified base currency.

**Endpoint:** `GET /api/rates/insights/{baseCurrency}`

**Parameters:**
- `baseCurrency` (path parameter): The base currency code (e.g., "USD", "EUR")

**Response:**

```json
{
  "baseCurrency": "USD",
  "strongestCurrencies": [
    {
      "key": "GBP",
      "value": 0.79
    },
    {
      "key": "CHF",
      "value": 0.91
    },
    {
      "key": "EUR",
      "value": 0.92
    }
  ],
  "weakestCurrencies": [
    {
      "key": "JPY",
      "value": 109.5
    },
    {
      "key": "NZD",
      "value": 1.59
    },
    {
      "key": "AUD",
      "value": 1.48
    }
  ],
  "averageExchangeRate": 16.57,
  "volatilityIndex": 6.53,
  "currencyStabilityScore": 34.7,
  "recommendation": "Volatile base currency, exercise caution."
}
```

## Error Codes

| Error Code | Description |
|------------|-------------|
| EXR_001 | Invalid currency code |
| EXR_002 | Rate provider error |
| EXR_003 | Rate limit exceeded |
| EXR_004 | Authentication failed |
| EXR_999 | Unexpected error |

## Error Response Format

All errors are returned with a standardized format:

```json
{
  "timestamp": "2025-10-29T15:04:05Z",
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "errorCode": "EXR_001",
  "message": "Invalid currency code: XYZ",
  "details": "Please provide a valid currency code"
}
```