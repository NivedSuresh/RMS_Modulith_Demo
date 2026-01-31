# RMS POS System - Spring Modulith Demo

A production-ready Point of Sale system demonstrating **Spring Modulith** capabilities with event-driven architecture, hexagonal design, and easy microservices migration.

## 🎯 Purpose

This project showcases Spring Modulith's benefits to management teams:
- **Modular Monolith** architecture for faster development
- **Event-Driven** design for scalability
- **Easy Migration** to microservices when needed
- **Built-in Outbox Pattern** for reliability

## 🏗️ Architecture

### Modules

| Module | Responsibility | Schema |
|--------|---------------|--------|
| **POS** | Accept orders via REST API | `rms_pos` |
| **Inventory** | Manage stock levels | `rms_inventory` |
| **Notification** | Send notifications | `rms_notification` |
| **Analytics** | Track metrics | `rms_analytics` |

### Event Flow

```
POST /api/orders/accept
    ↓
OrderAcceptedEvent (saved to event_publication table)
    ↓           ↓              ↓
Inventory  Notification  Analytics
    ↓
InventoryUpdatedEvent
    ↓           ↓
Notification  Analytics
```

## ✨ Features Demonstrated

### 1. **Event-Driven Architecture**
- Asynchronous module communication
- Event multicasting (one event, multiple listeners)
- Loose coupling between modules

### 2. **Transactional Outbox Pattern**
- Events persisted in `event_publication` table
- No lost events
- Automatic retry on failure
- Built-in audit trail

### 3. **Hexagonal Architecture**
- Domain, Application, Infrastructure, Presentation layers
- Technology-independent business logic
- Easy to test and maintain

### 4. **Separate Schema per Module**
- Data isolation
- Independent evolution
- Ready for database-per-service pattern

### 5. **Event Externalization**
- Events marked with `@Externalized`
- Ready for Kafka integration
- No code changes needed for migration

## 🚀 Quick Start

**For the fastest setup, see [QUICKSTART.md](QUICKSTART.md)**

### Prerequisites

```bash
# Start PostgreSQL
docker run --name postgres-rms \
  -e POSTGRES_PASSWORD=password \
  -p 5432:5432 \
  -d postgres:15

# Create database
docker exec -it postgres-rms psql -U postgres -c "CREATE DATABASE rms_pos;"
```

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
cd pos
mvn spring-boot:run
```

**Note:** The application automatically seeds initial inventory data (5 products) via `DataInitializer`.

### Seed Additional Test Data (Optional)

If you want more sample data for testing:

```bash
# Run the seed script
docker exec -i postgres-rms psql -U postgres -d rms_pos < seed-data.sql
```

See [seed-data.sql](seed-data.sql) for details on what data is seeded.

### Test the System

Use the provided `sample-requests.http` file or:

```bash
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

**For complete testing instructions, see [TESTING.md](TESTING.md)**

## 📊 Verify Event Flow

Connect to PostgreSQL and run:

```sql
-- Check outbox pattern (event_publication table)
SELECT * FROM event_publication ORDER BY publication_date DESC;

-- Check orders in POS schema
SELECT * FROM rms_pos.orders;

-- Check inventory deduction
SELECT * FROM rms_inventory.inventory_items;

-- Check notifications created
SELECT * FROM rms_notification.notifications;

-- Check analytics metrics
SELECT * FROM rms_analytics.order_metrics;
```

## 📁 Project Structure

```
RMS_Modulith_Demo/
├── shared_kernal/              # Shared domain events and value objects
│   └── src/main/java/org/datamate/shared/
│       ├── events/             # OrderAcceptedEvent, InventoryUpdatedEvent
│       └── valueobjects/       # Money
│
├── pos/                        # Main Spring Boot application
│   └── src/main/java/org/datamate/pos/
│       ├── rms_pos/            # POS Module
│       │   ├── domain/         # Order, OrderItem, OrderStatus
│       │   ├── application/    # AcceptOrderService, ports
│       │   ├── infrastructure/ # JPA entities, repositories
│       │   └── presentation/   # OrderController, DTOs
│       │
│       ├── rms_inventory/      # Inventory Module
│       │   ├── domain/         # InventoryItem
│       │   ├── application/    # InventoryService, OrderEventListener
│       │   └── infrastructure/ # JPA entities, repositories
│       │
│       ├── rms_notification/   # Notification Module
│       │   ├── domain/         # Notification
│       │   ├── application/    # NotificationService, NotificationEventListener
│       │   └── infrastructure/ # JPA entities, repositories
│       │
│       └── rms_analytics/      # Analytics Module
│           ├── domain/         # OrderMetrics
│           ├── application/    # MetricsService, AnalyticsEventListener
│           └── infrastructure/ # JPA entities, repositories
│
├── sample-requests.http        # Sample API requests
└── ARCHITECTURE.md             # Detailed architecture documentation
```

## 🎓 Standards Implemented

### 1. **Hexagonal Architecture (Ports & Adapters)**
- Clear separation of concerns
- Domain layer independent of infrastructure
- Easy to test and swap implementations

### 2. **Domain-Driven Design (DDD)**
- Aggregates: Order, InventoryItem, Notification, OrderMetrics
- Value Objects: OrderItem, Money
- Domain Events: OrderAcceptedEvent, InventoryUpdatedEvent

### 3. **Event-Driven Architecture**
- Asynchronous communication via events
- Event multicasting (one-to-many)
- Transactional outbox pattern

### 4. **Database per Module**
- Separate PostgreSQL schemas
- Data isolation and independence
- Migration-ready

## 🔄 Migration to Microservices

The system is designed for easy migration:

### What Stays the Same ✅
- Domain logic (hexagonal architecture)
- Event contracts (shared kernel)
- Business rules
- Port interfaces

### What Changes ❌
- Event bus: In-memory → Kafka
- Database: Shared → Separate
- Deployment: Monolith → Microservice

### Migration Steps

1. **Extract module** to new Spring Boot project
2. **Separate database** for the service
3. **Enable Kafka** (events already marked with `@Externalized`)
4. **Deploy independently**

**No rewrite needed!** Just configuration changes.

## 📈 Benefits for Management

1. **Faster Time to Market**: Start simple, scale when needed
2. **Lower Initial Costs**: Single deployment, one database
3. **Future-Proof**: Built for microservices from day one
4. **Built-in Reliability**: Outbox pattern prevents data loss
5. **Easy Scaling**: Migrate modules independently

## 📚 Documentation

- **[README.md](README.md)** - This file, project overview and quick start
- **[QUICKSTART.md](QUICKSTART.md)** - 5-minute quick start guide with test scenarios
- **[ARCHITECTURE.md](ARCHITECTURE.md)** - Detailed architecture documentation and design decisions
- **[STANDARDS.md](STANDARDS.md)** - Complete list of implemented standards and compliance
- **[TESTING.md](TESTING.md)** - Comprehensive testing guide with step-by-step instructions
- **[sample-requests.http](sample-requests.http)** - API request examples for testing
- **[seed-data.sql](seed-data.sql)** - SQL script to seed additional test data
- **[database-verification.sql](database-verification.sql)** - SQL queries for database inspection

## 🛠️ Technology Stack

- **Spring Boot 4.0.2**
- **Spring Modulith 2.0.2**
- **PostgreSQL 15**
- **Java 25**
- **Lombok**
- **Spring Data JPA**
- **Spring Kafka** (optional)

## 📝 Key Concepts

### Transactional Outbox Pattern

Events are saved to `event_publication` table in the same transaction as business data:

```java
@Transactional
public OrderResult acceptOrder(AcceptOrderCommand command) {
    Order order = Order.create(...);
    orderRepository.save(order);           // Saved to rms_pos.orders
    eventPublisher.publishEvent(event);    // Saved to event_publication
    return result;                         // Both commit together
}
```

### Event Multicasting

Single event triggers multiple listeners across different modules:

```java
// POS Module publishes
eventPublisher.publishEvent(new OrderAcceptedEvent(...));

// Multiple modules listen
@ApplicationModuleListener  // Inventory Module
void onOrderAccepted(OrderAcceptedEvent event) { ... }

@ApplicationModuleListener  // Notification Module
void onOrderAccepted(OrderAcceptedEvent event) { ... }

@ApplicationModuleListener  // Analytics Module
void onOrderAccepted(OrderAcceptedEvent event) { ... }
```

## 🧪 Testing

```bash
# Run tests
mvn test

# Run with coverage
mvn clean verify
```

## 📞 Support

For questions or issues, please refer to:
- [Spring Modulith Documentation](https://spring.io/projects/spring-modulith)
- [ARCHITECTURE.md](ARCHITECTURE.md) for detailed design decisions

## 📄 License

This is a demo project for educational purposes.

---

**Built with ❤️ using Spring Modulith**
