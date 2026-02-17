# URL Shortener API Testing Guide

This guide provides commands for testing the URL shortener API endpoints using curl.

## Prerequisites

Before running the tests, make sure:

1. The application is running on localhost:8080
2. MySQL database is up and running
3. You have a seller created in the database (see below for setup command)

## Database Setup

```sql
-- Connect to database
mysql -u root -p url_shortener_db

-- Create a test seller
INSERT INTO sellers (name, email, created_at) VALUES ('Test Seller', 'test@example.com', NOW());

-- Verify seller was created
SELECT * FROM sellers;
```

## API Endpoints

### 1. Create Short URL

```bash
# Create a short URL
curl -X POST http://localhost:8080/links \
  -H "Content-Type: application/json" \
  -d '{"targetUrl": "https://www.example.com/very/long/url", "sellerId": 1}'

# Test idempotency - should return the same short code
curl -X POST http://localhost:8080/links \
  -H "Content-Type: application/json" \
  -d '{"targetUrl": "https://www.example.com/very/long/url", "sellerId": 1}'

# Create a different URL
curl -X POST http://localhost:8080/links \
  -H "Content-Type: application/json" \
  -d '{"targetUrl": "https://www.example.com/another/url", "sellerId": 1}'
```

### 2. Access Short URL

```bash
# Open in browser (replace ABC123 with actual short code from create response)
# This will redirect to target URL and trigger async fraud validation
open http://localhost:8080/ABC123

# Or use curl with -L to follow redirects
curl -L http://localhost:8080/ABC123
```

### 3. Get Statistics

```bash
# Get global stats with default pagination
curl http://localhost:8080/stats

# Get stats with pagination parameters
curl "http://localhost:8080/stats?page=0&size=5"

# Sort by total clicks (descending)
curl "http://localhost:8080/stats?sortBy=totalClicks&sortDirection=DESC"

# Sort by creation date (ascending)
curl "http://localhost:8080/stats?sortBy=createdAt&sortDirection=ASC"
```

## Database Verification

```sql
-- Check the links table
SELECT * FROM links;

-- Check click events
SELECT * FROM click_events;

-- Check monthly earnings
SELECT * FROM monthly_earnings;

-- Check seller wallet updates
SELECT * FROM seller_wallets;

-- Check fraud validation events
SELECT * FROM fraud_validation_events;

-- Check reward transactions
SELECT * FROM reward_transactions;
```

## Testing Concurrency

To test concurrent updates, you can use the following script to simulate multiple clicks happening at the same time:

```bash
#!/bin/bash

# Replace ABC123 with an actual short code
SHORT_CODE="ABC123"
URL="http://localhost:8080/$SHORT_CODE"

# Number of concurrent requests
NUM_REQUESTS=10

# Function to make request
make_request() {
  curl -s -L "$URL" > /dev/null &
}

# Launch multiple requests in parallel
echo "Sending $NUM_REQUESTS concurrent requests..."
for i in $(seq 1 $NUM_REQUESTS); do
  make_request
done

# Wait for all requests to complete
wait

echo "All requests completed"
```

Save this script as `test_concurrent.sh`, make it executable with `chmod +x test_concurrent.sh`, and run it to test concurrent access.

## Expected Database Growth

After running the tests, you should see:

1. Entries in the `links` table for each created short URL
2. Entries in the `click_events` table for each click
3. Updates to `seller_wallets` with rewards from successful fraud validations
4. Entries in `monthly_earnings` aggregating earnings by month
5. Records in `fraud_validation_events` showing validation processing
6. Records in `reward_transactions` for each successful reward processing