# RMS POS System - Spring Modulith Architecture

## Overview

This is a production-ready Point of Sale (POS) system built with **Spring Modulith** to demonstrate the benefits of modular monolith architecture and ease of migration to microservices.

## Architecture Standards Implemented

### 1. **Hexagonal Architecture (Ports & Adapters)**

Each module follows clean hexagonal architecture:

```
rms_pos/
├── domain/          # Pure business logic, aggregates, value objects
├── application/     # Use cases, ports (interfaces), services
│   ├── port/
│   │   ├── in/     # Input ports (use cases)
│   │   └── out/    # Output ports (repositories, external services)
│   ├── service/    # Application services
│   └── listener/   # Event listeners
├── infrastructure/  # Technical adapters (JPA, messaging)
└── presentation/    # REST controllers, DTOs
```

**Benefits:**
- Business logic isolated from technical concerns
- Easy to test (mock ports)
- Technology-agnostic domain layer
- Simple to swap implementations

### 2. **Event-Driven Architecture**

**Event Flow:**
```
POST /api/orders/accept
    ↓
[POS Module] → OrderAcceptedEvent → event_publication table (Outbox)
    ↓                    ↓                      ↓
[Inventory]      [Notification]          [Analytics]
    ↓
InventoryUpdatedEvent → event_publication table
    ↓                    ↓
[Notification]      [Analytics]
```

**Key Features:**
- **Asynchronous Communication**: Modules communicate via domain events
- **Loose Coupling**: No direct dependencies between modules
- **Event Multicasting**: Single event triggers multiple listeners
- **Transactional Outbox Pattern**: Built-in via `event_publication` table

### 3. **Database per Module Pattern**

Each module uses a separate PostgreSQL schema:

| Module | Schema | Tables |
|--------|--------|--------|
| POS | `rms_pos` | orders, order_items |
| Inventory | `rms_inventory` | inventory_items |
| Notification | `rms_notification` | notifications |
| Analytics | `rms_analytics` | order_metrics |
| Spring Modulith | `public` | event_publication |

**Benefits:**
- **Data Isolation**: Each module owns its data
- **Independent Evolution**: Schemas can evolve independently
- **Migration Ready**: Easy to split into separate databases

### 4. **Spring Modulith Features**

#### Transactional Outbox Pattern

Events are automatically persisted to `event_publication` table within the same transaction:

```java
@Service
@Transactional
public class AcceptOrderService {
    public OrderResult acceptOrder(AcceptOrderCommand command) {
        Order order = Order.create(...);
        order.accept();
        orderRepository.save(order);  // Transaction starts
        
        eventPublisher.publishEvent(event);  // Saved to event_publication
        
        return result;  // Transaction commits
    }
}
```

#### Event Externalization

Events marked with `@Externalized` are published to Kafka:

```java
@Externalized("order.accepted::#{#this.orderId}")
public record OrderAcceptedEvent(...) {}
```

#### Module Boundaries

Modules are defined via `package-info.java`:

```java
@ApplicationModule(
    displayName = "POS Module",
    allowedDependencies = {"shared_kernal"}
)
package org.datamate.pos.rms_pos;
```

### 5. **Domain-Driven Design**

**Aggregates:**
- `Order` - POS module aggregate root
- `InventoryItem` - Inventory module aggregate root
- `Notification` - Notification module aggregate root
- `OrderMetrics` - Analytics module aggregate root

**Value Objects:**
- `OrderItem` - Immutable order line item
- `Money` - Monetary amounts with currency (in shared kernel)

**Domain Events:**
- `OrderAcceptedEvent` - Published when order is accepted
- `InventoryUpdatedEvent` - Published when stock changes

## Module Descriptions

### 1. POS Module (`rms_pos`)

**Responsibility**: Accept and manage customer orders

**API Endpoints:**
- `POST /api/orders/accept` - Accept a new order

**Events Published:**
- `OrderAcceptedEvent`

**Database Schema**: `rms_pos`

### 2. Inventory Module (`rms_inventory`)

**Responsibility**: Manage product inventory and stock levels

**Events Consumed:**
- `OrderAcceptedEvent` → Deducts stock

**Events Published:**
- `InventoryUpdatedEvent`

**Database Schema**: `rms_inventory`

### 3. Notification Module (`rms_notification`)

**Responsibility**: Send notifications for various events

**Events Consumed:**
- `OrderAcceptedEvent` → Notify customer
- `InventoryUpdatedEvent` → Low stock alerts

**Database Schema**: `rms_notification`

**Demonstrates**: Event multicasting (listens to multiple event types)

### 4. Analytics Module (`rms_analytics`)

**Responsibility**: Track metrics and analytics

**Events Consumed:**
- `OrderAcceptedEvent` → Record order metrics
- `InventoryUpdatedEvent` → Track inventory changes

**Database Schema**: `rms_analytics`

**Demonstrates**: Event multicasting (same events as Notification module)

## Event Multicasting Demonstration

The system demonstrates event multicasting where a single event triggers multiple listeners:

```
OrderAcceptedEvent
    ├── InventoryModule.OrderEventListener
    ├── NotificationModule.NotificationEventListener
    └── AnalyticsModule.AnalyticsEventListener

InventoryUpdatedEvent
    ├── NotificationModule.NotificationEventListener
    └── AnalyticsModule.AnalyticsEventListener
```

## Migration Path to Microservices

The architecture is designed for easy migration to microservices:

### Current State (Modular Monolith)
- Single deployment unit
- Separate schemas in one database
- In-memory event bus
- Shared JVM

### Migration Steps

1. **Extract Module to Microservice**
   ```
   - Copy module package to new Spring Boot project
   - Update dependencies (remove other modules)
   - Keep hexagonal architecture intact
   ```

2. **Separate Database**
   ```
   - Create new database for the service
   - Migrate schema from shared database
   - Update datasource configuration
   ```

3. **Enable Kafka**
   ```
   - Events already marked with @Externalized
   - Configure Kafka connection
   - No code changes needed!
   ```

4. **Deploy Independently**
   ```
   - Deploy as separate service
   - Scale independently
   - Monitor separately
   ```

### What Doesn't Change
- ✅ Domain logic (hexagonal architecture)
- ✅ Event contracts (shared kernel)
- ✅ Business rules
- ✅ Port interfaces

### What Changes
- ❌ Event bus (in-memory → Kafka)
- ❌ Database (shared → separate)
- ❌ Deployment (monolith → microservice)
- ❌ Communication (synchronous → asynchronous)

## Benefits for Management

### 1. **Faster Time to Market**
- Start with modular monolith (simpler deployment)
- Add features quickly within modules
- Migrate to microservices when needed

### 2. **Lower Initial Costs**
- Single deployment unit
- One database to manage
- Simpler infrastructure

### 3. **Future-Proof Architecture**
- Built for microservices from day one
- Migrate modules independently
- No big-bang rewrite needed

### 4. **Built-in Reliability**
- Transactional outbox pattern prevents data loss
- Event replay capability
- Audit trail via event_publication table

### 5. **Easy Scaling**
- Scale entire application initially
- Later, scale individual microservices
- Identify bottlenecks before splitting

## Running the Application

### Prerequisites
```bash
# PostgreSQL
docker run --name postgres-rms -e POSTGRES_PASSWORD=password -p 5432:5432 -d postgres:15

# Create database
docker exec -it postgres-rms psql -U postgres -c "CREATE DATABASE rms_pos;"

# Optional: Kafka (for event externalization)
docker-compose up -d kafka
```

### Build and Run
```bash
cd pos
mvn clean install
mvn spring-boot:run
```

### Test the System
```bash
# Accept an order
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
      }
    ]
  }'
```

### Verify Event Flow
```sql
-- Check outbox table
SELECT * FROM event_publication ORDER BY publication_date DESC;

-- Check orders
SELECT * FROM rms_pos.orders;

-- Check inventory
SELECT * FROM rms_inventory.inventory_items;

-- Check notifications
SELECT * FROM rms_notification.notifications;

-- Check analytics
SELECT * FROM rms_analytics.order_metrics;
```

## Key Takeaways for Management

1. **Spring Modulith** provides the best of both worlds:
   - Simplicity of monolith during development
   - Flexibility of microservices for scaling

2. **Built-in Outbox Pattern** ensures:
   - No lost events
   - Reliable event processing
   - Audit trail

3. **Event-Driven Architecture** enables:
   - Loose coupling between modules
   - Easy to add new features
   - Scalable design

4. **Hexagonal Architecture** guarantees:
   - Testable code
   - Technology independence
   - Easy maintenance

5. **Migration Path** is clear:
   - No rewrite needed
   - Migrate one module at a time
   - Minimize risk

## Conclusion

This architecture demonstrates that you can build a modular, scalable, and maintainable system without the complexity of microservices from day one. When the time comes to scale, the migration path is clear and low-risk.
