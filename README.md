# URL Shortener - Spring Boot Application

A URL shortener service built with Spring Boot that provides URL shortening capabilities, click tracking, fraud validation, and seller rewards.

## System Requirements

- Java 17 or higher
- Maven 3.6.0 or higher
- MySQL 8.0

## Features

- **URL Shortening**: Creates short, unique URLs from long URLs
- **Idempotent Creation**: Same target URL always returns the same short URL
- **Click Tracking**: Records clicks on shortened URLs
- **Fraud Validation**: Validates clicks with 50% pass rate (simulated)
- **Seller Rewards**: Rewards $0.05 to sellers on successful fraud validation
- **Stats Reporting**: Returns a paginated list of links with monthly earnings breakdown
- **Concurrency Handling**: Protects against race conditions and lost updates

## Database Schema

The application uses the following entities:
- **Link**: Stores short codes and target URLs
- **Seller**: Represents users who create shortened links
- **SellerWallet**: Manages seller balances with concurrency protection
- **ClickEvent**: Tracks clicks and fraud validation status
- **MonthlyEarnings**: Aggregates earnings data by month
- **RewardTransaction**: Records rewards for idempotency
- **FraudValidationEvent**: Manages asynchronous fraud validation processing

## API Endpoints

### POST /links
Creates a short URL from a target URL.

#### Request
```json
{
  "targetUrl": "https://www.example.com/very/long/url/that/needs/shortening",
  "sellerId": 1
}
```

#### Response
```json
{
  "shortCode": "Ab12Cd",
  "shortUrl": "http://localhost:8080/Ab12Cd",
  "targetUrl": "https://www.example.com/very/long/url/that/needs/shortening",
  "createdAt": "2023-12-01T12:34:56",
  "existing": false
}
```

### GET /{shortCode}
Redirects to the target URL. Triggers an asynchronous fraud validation that rewards the seller with $0.05 if validation passes.

### GET /stats
Returns a paginated list of generated links with click and earnings data.

## Project Structure

```
com.example.urlshortener/
├── controller/
│   ├── LinkController.java - Creates short links
│   ├── RedirectController.java - Handles redirects
│   └── StatsController.java - Provides statistics (coming soon)
├── service/
│   ├── LinkService.java - Link operations interface
│   ├── impl/
│   │   └── LinkServiceImpl.java - Implementation with idempotency
│   └── async/
│       └── FraudValidationService.java (coming soon)
├── repository/
│   ├── LinkRepository.java
│   ├── SellerRepository.java
│   ├── SellerWalletRepository.java
│   └── RewardTransactionRepository.java
├── model/
│   ├── entity/
│   │   ├── Link.java
│   │   ├── ClickEvent.java
│   │   ├── Seller.java
│   │   ├── SellerWallet.java
│   │   ├── MonthlyEarnings.java
│   │   ├── RewardTransaction.java
│   │   └── FraudValidationEvent.java
│   └── dto/
│       ├── LinkCreationRequest.java
│       └── LinkCreationResponse.java
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── ShortCodeGenerationException.java
│   └── GlobalExceptionHandler.java
├── config/
│   ├── AppConfig.java - Application configuration
│   └── AsyncConfig.java - Async processing configuration
└── util/
    └── ShortCodeGenerator.java - Generates short URL codes
```

## Setting Up the Application

1. Create the database:
```sql
CREATE DATABASE url_shortener_db;
```

2. Configure application.properties with your database credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/url_shortener_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. Build the application:
```bash
mvn clean package
```

4. Run the application:
```bash
java -jar target/spring-boot-hello-world-0.0.1-SNAPSHOT.jar
```

## Testing the Application

Before testing the API endpoints, you need to create a seller in the database:

```sql
-- Connect to your database
mysql -u root -p url_shortener_db

-- Create a seller
INSERT INTO sellers (name, email, created_at) VALUES ('Test Seller', 'seller@example.com', NOW());
```

### Testing with curl

1. Create a shortened URL:
```bash
curl -X POST http://localhost:8080/links \
  -H "Content-Type: application/json" \
  -d '{"targetUrl": "https://www.example.com/very/long/url", "sellerId": 1}'
```

2. Use the short URL in a browser to test redirection.

3. Test idempotency by repeating the same request - you should get the same short code back.

## Concurrency Handling

The application implements several strategies to handle concurrency:

1. **Optimistic Locking**: Uses @Version field for wallet updates
2. **Transaction Isolation**: Uses SERIALIZABLE isolation level for financial operations
3. **Retry Mechanism**: Implements exponential backoff for conflict resolution
4. **Idempotency Keys**: Prevents duplicate processing of rewards

## Technologies Used

- **Spring Boot 3.2.0** - Application framework
- **Spring Web** - REST API framework
- **Spring Data JPA** - Database ORM
- **MySQL 8.0** - Database
- **Docker** - Containerization (optional)
- **Maven** - Build tool
- **Java 17** - Programming language
- **Hibernate Validator** - Request validation
