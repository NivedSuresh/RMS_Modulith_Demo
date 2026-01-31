# Testing Guide - Spring Modulith POS System

## Prerequisites

### 1. Start PostgreSQL

```bash
# Using Docker (recommended)
docker run --name postgres-rms \
  -e POSTGRES_PASSWORD=password \
  -p 5432:5432 \
  -d postgres:15

# Wait a few seconds for PostgreSQL to start, then create database
docker exec -it postgres-rms psql -U postgres -c "CREATE DATABASE rms_pos;"
```

### 2. Verify PostgreSQL is Running

```bash
# Check if container is running
docker ps | grep postgres-rms

# Connect to PostgreSQL
docker exec -it postgres-rms psql -U postgres -d rms_pos
```

## Step-by-Step Testing Guide

### Step 1: Build the Application

```bash
cd /Users/apple/Documents/Java\ Projects/RMS_Modulith_Demo

# Clean build
mvn clean install

# Verify build success
# You should see "BUILD SUCCESS"
```

### Step 2: Start the Application

```bash
cd pos
mvn spring-boot:run
```

**What to Look For:**
- Application starts on port 8080
- You'll see logs showing:
  - "Initializing demo data..." (DataInitializer)
  - "Demo data initialized successfully!"
  - Hibernate creating schemas and tables
  - "Started PosApplication"

**Expected Schemas Created:**
- `public` (event_publication table)
- `rms_pos` (orders, order_items)
- `rms_inventory` (inventory_items)
- `rms_notification` (notifications)
- `rms_analytics` (order_metrics)

### Step 3: Verify Initial Data (Optional)

The application automatically seeds inventory data via `DataInitializer`. To verify:

```bash
# In another terminal, connect to PostgreSQL
docker exec -it postgres-rms psql -U postgres -d rms_pos

# Check inventory
SELECT product_id, product_name, quantity_in_stock 
FROM rms_inventory.inventory_items 
ORDER BY product_id;

# You should see 5 products:
# PROD-001: Burger (100 units)
# PROD-002: Pizza (50 units)
# PROD-003: Pasta (75 units)
# PROD-004: Salad (30 units)
# PROD-005: Soda (200 units)
```

### Step 4: Seed Additional Data (Optional)

If you want more test data, run the seed script:

```bash
# From PostgreSQL prompt
\i /Users/apple/Documents/Java\ Projects/RMS_Modulith_Demo/seed-data.sql

# Or from command line
docker exec -i postgres-rms psql -U postgres -d rms_pos < /Users/apple/Documents/Java\ Projects/RMS_Modulith_Demo/seed-data.sql
```

### Step 5: Test the API

#### Option A: Using curl

```bash
# Test 1: Accept a simple order
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "items": [
      {
        "productId": "PROD-001",
        "productName": "Burger",
        "quantity": 2,
        "unitPrice": 9.99
      },
      {
        "productId": "PROD-005",
        "productName": "Soda",
        "quantity": 2,
        "unitPrice": 2.50
      }
    ]
  }'
```

**Expected Response:**
```json
{
  "orderId": "some-uuid-here",
  "customerName": "John Doe",
  "totalAmount": 24.98,
  "status": "ACCEPTED"
}
```

#### Option B: Using the HTTP File

If you're using IntelliJ IDEA or VS Code with REST Client extension:

1. Open `sample-requests.http`
2. Click the "Run" button next to any request
3. View the response in the editor

#### Test 2: Large Order (Triggers Low Stock Alert)

```bash
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Jane Smith",
    "items": [
      {
        "productId": "PROD-004",
        "productName": "Salad",
        "quantity": 25,
        "unitPrice": 6.99
      }
    ]
  }'
```

This will trigger a low stock notification because Salad only has 30 units initially.

### Step 6: Verify Event Flow

#### Check Application Logs

Watch the console output. You should see:

```
INFO  - POS module: Order accepted for customer: John Doe
INFO  - Inventory module received OrderAcceptedEvent for order: <uuid>
INFO  - Deducting 2 units of product PROD-001 from inventory
INFO  - Successfully deducted stock for product PROD-001
INFO  - Notification module received OrderAcceptedEvent for order: <uuid>
INFO  - Sending notification [ORDER_ACCEPTED] to John Doe: Order Accepted
INFO  - Analytics module received OrderAcceptedEvent for order: <uuid>
INFO  - Recorded order metrics for 2026-01-31: Orders=1, Revenue=24.98, Items=4
INFO  - Inventory module received InventoryUpdatedEvent for product: PROD-001
INFO  - Notification module received InventoryUpdatedEvent for product: PROD-001
INFO  - Analytics module received InventoryUpdatedEvent for product: PROD-001
```

#### Check Database

```sql
-- 1. Check Outbox Pattern (event_publication table)
SELECT 
    id,
    event_type,
    publication_date,
    completion_date,
    listener_id
FROM event_publication 
ORDER BY publication_date DESC 
LIMIT 10;

-- You should see:
-- - OrderAcceptedEvent (published)
-- - InventoryUpdatedEvent (published for each product)
-- - completion_date should be filled (events processed)


-- 2. Check Order Created
SELECT * FROM rms_pos.orders ORDER BY created_at DESC LIMIT 5;

SELECT 
    o.customer_name,
    oi.product_id,
    oi.product_name,
    oi.quantity,
    oi.unit_price
FROM rms_pos.orders o
JOIN rms_pos.order_items oi ON o.order_id = oi.order_id
ORDER BY o.created_at DESC;


-- 3. Check Inventory Deducted
SELECT 
    product_id,
    product_name,
    quantity_in_stock,
    (quantity_in_stock - reserved_quantity) as available
FROM rms_inventory.inventory_items
WHERE product_id IN ('PROD-001', 'PROD-005')
ORDER BY product_id;

-- PROD-001 should now have 98 units (100 - 2)
-- PROD-005 should now have 198 units (200 - 2)


-- 4. Check Notifications Created
SELECT 
    type,
    title,
    recipient,
    status,
    created_at
FROM rms_notification.notifications
ORDER BY created_at DESC
LIMIT 5;

-- You should see:
-- - ORDER_ACCEPTED notification for John Doe
-- - Possibly INVENTORY_LOW_STOCK if any product is low


-- 5. Check Analytics Updated
SELECT 
    date,
    total_orders,
    total_revenue,
    total_items_sold,
    ROUND(total_revenue / total_orders, 2) as avg_order_value
FROM rms_analytics.order_metrics
WHERE date = CURRENT_DATE;

-- Should show today's metrics with your test order
```

### Step 7: Test Event Multicasting

Send multiple orders and observe that:

1. **OrderAcceptedEvent** triggers:
   - Inventory deduction
   - Notification creation
   - Analytics update

2. **InventoryUpdatedEvent** triggers:
   - Notification (if low stock)
   - Analytics tracking

```bash
# Send 3 orders quickly
for i in {1..3}; do
  curl -X POST http://localhost:8080/api/orders/accept \
    -H "Content-Type: application/json" \
    -d '{
      "customerName": "Customer '$i'",
      "items": [
        {"productId": "PROD-001", "productName": "Burger", "quantity": 1, "unitPrice": 9.99}
      ]
    }'
  sleep 1
done
```

Then check:

```sql
-- Should see 3 orders
SELECT COUNT(*) FROM rms_pos.orders WHERE customer_name LIKE 'Customer%';

-- Should see 3 notifications
SELECT COUNT(*) FROM rms_notification.notifications 
WHERE message LIKE '%Customer%';

-- Should see updated analytics
SELECT * FROM rms_analytics.order_metrics WHERE date = CURRENT_DATE;

-- Should see multiple events in outbox
SELECT event_type, COUNT(*) 
FROM event_publication 
WHERE DATE(publication_date) = CURRENT_DATE
GROUP BY event_type;
```

### Step 8: Test Low Stock Notification

```bash
# Order that will trigger low stock (< 10 units remaining)
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Big Order Customer",
    "items": [
      {
        "productId": "PROD-004",
        "productName": "Salad",
        "quantity": 25,
        "unitPrice": 6.99
      }
    ]
  }'
```

Check logs for:
```
WARN  - Low stock notification created for product: PROD-004
```

Check database:
```sql
SELECT * FROM rms_notification.notifications 
WHERE type = 'INVENTORY_LOW_STOCK' 
ORDER BY created_at DESC 
LIMIT 1;
```

## Verification Checklist

Run through this checklist to verify everything works:

- [ ] PostgreSQL is running
- [ ] Database `rms_pos` is created
- [ ] Application starts successfully
- [ ] 5 schemas are created (public, rms_pos, rms_inventory, rms_notification, rms_analytics)
- [ ] Initial inventory data is seeded (5 products)
- [ ] POST /api/orders/accept returns 201 with order details
- [ ] Order is saved in `rms_pos.orders` table
- [ ] Inventory is deducted in `rms_inventory.inventory_items`
- [ ] Notification is created in `rms_notification.notifications`
- [ ] Analytics is updated in `rms_analytics.order_metrics`
- [ ] Events are in `event_publication` table
- [ ] Events are marked as completed (completion_date is set)
- [ ] Low stock notification triggers when stock < 10
- [ ] Logs show event processing across all modules

## Troubleshooting

### Issue: Application won't start

**Solution:**
```bash
# Check if PostgreSQL is running
docker ps | grep postgres-rms

# Check if database exists
docker exec -it postgres-rms psql -U postgres -l | grep rms_pos

# Check application.properties has correct credentials
cat pos/src/main/resources/application.properties | grep datasource
```

### Issue: Tables not created

**Solution:**
```bash
# Check Hibernate DDL setting
cat pos/src/main/resources/application.properties | grep ddl-auto
# Should be: spring.jpa.hibernate.ddl-auto=update

# Restart application to trigger schema creation
```

### Issue: Events not processing

**Solution:**
```sql
-- Check if events are stuck
SELECT * FROM event_publication WHERE completion_date IS NULL;

-- Check application logs for errors
-- Restart application to republish outstanding events
```

### Issue: Inventory not deducting

**Solution:**
```bash
# Check logs for errors
# Verify product_id matches exactly (case-sensitive)
# Check if InsufficientStockException is thrown
```

## Advanced Testing

### Test with Kafka (Optional)

If you want to test event externalization to Kafka:

```bash
# Start Kafka
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
  apache/kafka:latest

# Events will be published to Kafka topics:
# - order.accepted
# - inventory.updated
```

### Load Testing

```bash
# Install Apache Bench
brew install httpd

# Run load test (100 requests, 10 concurrent)
ab -n 100 -c 10 -p order.json -T application/json \
  http://localhost:8080/api/orders/accept

# Where order.json contains your order payload
```

### Monitor Event Processing

```sql
-- Real-time event monitoring
SELECT 
    event_type,
    COUNT(*) as total,
    SUM(CASE WHEN completion_date IS NULL THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN completion_date IS NOT NULL THEN 1 ELSE 0 END) as completed
FROM event_publication
GROUP BY event_type;

-- Refresh every 2 seconds
\watch 2
```

## Cleanup

```bash
# Stop application (Ctrl+C in terminal)

# Stop and remove PostgreSQL
docker stop postgres-rms
docker rm postgres-rms

# Or just stop (keeps data)
docker stop postgres-rms

# Restart later
docker start postgres-rms
```

## Next Steps

1. **Explore the code** - Check out the hexagonal architecture
2. **Modify events** - Add new event types
3. **Add modules** - Create a new module (e.g., Payment)
4. **Migrate to microservice** - Extract Inventory module
5. **Add Kafka** - Enable event externalization
6. **Add tests** - Write integration tests

## Quick Reference

### Useful SQL Queries

```sql
-- View all schemas
SELECT schema_name FROM information_schema.schemata 
WHERE schema_name LIKE 'rms_%' OR schema_name = 'public';

-- Count records in all tables
SELECT 'Orders' as table_name, COUNT(*) FROM rms_pos.orders
UNION ALL SELECT 'Inventory', COUNT(*) FROM rms_inventory.inventory_items
UNION ALL SELECT 'Notifications', COUNT(*) FROM rms_notification.notifications
UNION ALL SELECT 'Analytics', COUNT(*) FROM rms_analytics.order_metrics
UNION ALL SELECT 'Events', COUNT(*) FROM event_publication;

-- Today's activity
SELECT 
    'Orders Today' as metric, COUNT(*)::text as value 
FROM rms_pos.orders WHERE DATE(created_at) = CURRENT_DATE
UNION ALL
SELECT 'Revenue Today', SUM(total_revenue)::text 
FROM rms_analytics.order_metrics WHERE date = CURRENT_DATE
UNION ALL
SELECT 'Notifications Today', COUNT(*)::text 
FROM rms_notification.notifications WHERE DATE(created_at) = CURRENT_DATE;
```

### Useful Commands

```bash
# View application logs
tail -f pos/logs/application.log

# Check if app is running
curl http://localhost:8080/actuator/health

# View all Java processes
jps -l

# Kill application
pkill -f "spring-boot:run"
```
