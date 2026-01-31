# Quick Start Guide - Spring Modulith POS System

## 🚀 Quick Start (5 Minutes)

### 1. Start PostgreSQL
```bash
docker run --name postgres-rms -e POSTGRES_PASSWORD=password -p 5432:5432 -d postgres:15
docker exec -it postgres-rms psql -U postgres -c "CREATE DATABASE rms_pos;"
```

### 2. Build & Run
```bash
cd /Users/apple/Documents/Java\ Projects/RMS_Modulith_Demo
mvn clean install
cd pos
mvn spring-boot:run
```

### 3. Test API
```bash
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "items": [
      {"productId": "PROD-001", "productName": "Burger", "quantity": 2, "unitPrice": 9.99},
      {"productId": "PROD-005", "productName": "Soda", "quantity": 2, "unitPrice": 2.50}
    ]
  }'
```

### 4. Verify Results
```bash
# Connect to database
docker exec -it postgres-rms psql -U postgres -d rms_pos

# Check event flow
SELECT * FROM event_publication ORDER BY publication_date DESC LIMIT 5;
SELECT * FROM rms_pos.orders ORDER BY created_at DESC LIMIT 1;
SELECT * FROM rms_inventory.inventory_items WHERE product_id IN ('PROD-001', 'PROD-005');
SELECT * FROM rms_notification.notifications ORDER BY created_at DESC LIMIT 3;
SELECT * FROM rms_analytics.order_metrics WHERE date = CURRENT_DATE;
```

---

## 📋 Available Products (Pre-seeded)

| Product ID | Name | Initial Stock |
|------------|------|---------------|
| PROD-001 | Burger | 100 |
| PROD-002 | Pizza | 50 |
| PROD-003 | Pasta | 75 |
| PROD-004 | Salad | 30 |
| PROD-005 | Soda | 200 |

---

## 🧪 Test Scenarios

### Scenario 1: Normal Order
```bash
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{"customerName": "Alice", "items": [{"productId": "PROD-001", "productName": "Burger", "quantity": 1, "unitPrice": 9.99}]}'
```
**Expected:** Order accepted, inventory deducted, notification sent, analytics updated

### Scenario 2: Low Stock Alert
```bash
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{"customerName": "Bob", "items": [{"productId": "PROD-004", "productName": "Salad", "quantity": 25, "unitPrice": 6.99}]}'
```
**Expected:** Order accepted + LOW_STOCK notification (Salad drops to 5 units)

### Scenario 3: Multiple Items
```bash
curl -X POST http://localhost:8080/api/orders/accept \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Charlie",
    "items": [
      {"productId": "PROD-001", "productName": "Burger", "quantity": 2, "unitPrice": 9.99},
      {"productId": "PROD-002", "productName": "Pizza", "quantity": 1, "unitPrice": 12.99},
      {"productId": "PROD-005", "productName": "Soda", "quantity": 3, "unitPrice": 2.50}
    ]
  }'
```
**Expected:** All items deducted, multiple InventoryUpdatedEvents

---

## 🔍 Verification Queries

### Check Event Multicasting
```sql
-- See how many listeners processed each event
SELECT 
    event_type,
    COUNT(DISTINCT listener_id) as listener_count,
    COUNT(*) as total_completions
FROM event_publication
WHERE completion_date IS NOT NULL
GROUP BY event_type;

-- Expected:
-- OrderAcceptedEvent: 3 listeners (Inventory, Notification, Analytics)
-- InventoryUpdatedEvent: 2 listeners (Notification, Analytics)
```

### Check Outbox Pattern
```sql
-- All events should be completed
SELECT 
    COUNT(*) as total_events,
    SUM(CASE WHEN completion_date IS NULL THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN completion_date IS NOT NULL THEN 1 ELSE 0 END) as completed
FROM event_publication;
```

### Check Module Data
```sql
-- Orders
SELECT customer_name, status, created_at FROM rms_pos.orders ORDER BY created_at DESC LIMIT 5;

-- Inventory
SELECT product_id, product_name, quantity_in_stock FROM rms_inventory.inventory_items ORDER BY quantity_in_stock;

-- Notifications
SELECT type, title, recipient, status FROM rms_notification.notifications ORDER BY created_at DESC LIMIT 5;

-- Analytics
SELECT date, total_orders, total_revenue, total_items_sold FROM rms_analytics.order_metrics ORDER BY date DESC;
```

---

## 📊 What to Show Management

### 1. Event-Driven Architecture (2 min)
- Show logs: One event triggers multiple modules
- Show `event_publication` table: Outbox pattern in action
- Explain: No lost events, automatic retry

### 2. Event Multicasting (2 min)
```sql
-- Show same event processed by multiple listeners
SELECT event_type, listener_id, completion_date 
FROM event_publication 
WHERE event_type LIKE '%OrderAccepted%'
ORDER BY publication_date DESC 
LIMIT 10;
```

### 3. Separate Schemas (1 min)
```sql
-- Show data isolation
SELECT schema_name FROM information_schema.schemata 
WHERE schema_name LIKE 'rms_%';
```

### 4. Hexagonal Architecture (2 min)
- Show `Order.java`: Pure domain logic, no framework dependencies
- Show `AcceptOrderService.java`: Application service
- Show `OrderController.java`: REST adapter
- Explain: Easy to test, easy to change

### 5. Migration Path (3 min)
- Events already marked with `@Externalized`
- Schemas already separated
- Just need to:
  1. Extract module to new project
  2. Point to separate database
  3. Enable Kafka
  4. Deploy

---

## 🐛 Troubleshooting

### App won't start
```bash
# Check PostgreSQL
docker ps | grep postgres-rms

# Check database exists
docker exec -it postgres-rms psql -U postgres -l | grep rms_pos

# Recreate database
docker exec -it postgres-rms psql -U postgres -c "DROP DATABASE IF EXISTS rms_pos;"
docker exec -it postgres-rms psql -U postgres -c "CREATE DATABASE rms_pos;"
```

### Events not processing
```sql
-- Check for stuck events
SELECT * FROM event_publication WHERE completion_date IS NULL;

-- Restart app to republish
```

### Inventory not deducting
```bash
# Check logs for InsufficientStockException
# Verify product_id is exact match (case-sensitive)
```

---

## 📁 Important Files

| File | Purpose |
|------|---------|
| [README.md](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/README.md) | Project overview |
| [ARCHITECTURE.md](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/ARCHITECTURE.md) | Detailed architecture |
| [STANDARDS.md](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/STANDARDS.md) | Standards compliance |
| [TESTING.md](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/TESTING.md) | Complete testing guide |
| [seed-data.sql](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/seed-data.sql) | Additional test data |
| [database-verification.sql](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/database-verification.sql) | Verification queries |
| [sample-requests.http](file:///Users/apple/Documents/Java%20Projects/RMS_Modulith_Demo/sample-requests.http) | API examples |

---

## 🎯 Key Metrics to Highlight

After running a few test orders:

```sql
-- Show event multicasting in action
SELECT 
    'Total Events Published' as metric,
    COUNT(DISTINCT id)::text as value
FROM event_publication
UNION ALL
SELECT 
    'Event Types',
    COUNT(DISTINCT event_type)::text
FROM event_publication
UNION ALL
SELECT 
    'Unique Listeners',
    COUNT(DISTINCT listener_id)::text
FROM event_publication
UNION ALL
SELECT 
    'Orders Processed',
    COUNT(*)::text
FROM rms_pos.orders
UNION ALL
SELECT 
    'Notifications Sent',
    COUNT(*)::text
FROM rms_notification.notifications
WHERE status = 'SENT';
```

---

## 🔄 Reset Everything

```bash
# Stop app (Ctrl+C)

# Reset database
docker exec -it postgres-rms psql -U postgres -c "DROP DATABASE rms_pos;"
docker exec -it postgres-rms psql -U postgres -c "CREATE DATABASE rms_pos;"

# Restart app
cd pos
mvn spring-boot:run
```

---

## ✅ Success Checklist

- [ ] PostgreSQL running
- [ ] App starts without errors
- [ ] 5 schemas created
- [ ] 5 products seeded
- [ ] POST /api/orders/accept works
- [ ] Events in `event_publication` table
- [ ] Inventory deducted
- [ ] Notifications created
- [ ] Analytics updated
- [ ] Logs show event processing

---

**Ready to impress management! 🚀**
