-- Spring Modulith RMS POS System - Database Verification Queries

-- ============================================================================
-- 1. VERIFY SCHEMAS
-- ============================================================================
-- Check all schemas created by the application
SELECT schema_name 
FROM information_schema.schemata 
WHERE schema_name LIKE 'rms_%' OR schema_name = 'public'
ORDER BY schema_name;

-- Expected schemas:
-- - public (event_publication table)
-- - rms_analytics
-- - rms_inventory
-- - rms_notification
-- - rms_pos


-- ============================================================================
-- 2. VERIFY OUTBOX PATTERN (Event Publication Table)
-- ============================================================================
-- Check event_publication table (Spring Modulith's outbox)
SELECT 
    id,
    event_type,
    publication_date,
    listener_id,
    completion_date
FROM event_publication 
ORDER BY publication_date DESC
LIMIT 10;

-- Check pending events (not yet processed)
SELECT COUNT(*) as pending_events
FROM event_publication
WHERE completion_date IS NULL;

-- Check completed events
SELECT COUNT(*) as completed_events
FROM event_publication
WHERE completion_date IS NOT NULL;


-- ============================================================================
-- 3. POS MODULE - Orders
-- ============================================================================
-- View all orders
SELECT 
    order_id,
    customer_name,
    status,
    created_at,
    accepted_at
FROM rms_pos.orders
ORDER BY created_at DESC;

-- View order items with details
SELECT 
    o.order_id,
    o.customer_name,
    oi.product_id,
    oi.product_name,
    oi.quantity,
    oi.unit_price,
    (oi.quantity * oi.unit_price) as line_total
FROM rms_pos.orders o
JOIN rms_pos.order_items oi ON o.order_id = oi.order_id
ORDER BY o.created_at DESC;

-- Calculate order totals
SELECT 
    o.order_id,
    o.customer_name,
    SUM(oi.quantity * oi.unit_price) as total_amount,
    SUM(oi.quantity) as total_items
FROM rms_pos.orders o
JOIN rms_pos.order_items oi ON o.order_id = oi.order_id
GROUP BY o.order_id, o.customer_name
ORDER BY o.created_at DESC;


-- ============================================================================
-- 4. INVENTORY MODULE - Stock Levels
-- ============================================================================
-- View current inventory
SELECT 
    product_id,
    product_name,
    quantity_in_stock,
    reserved_quantity,
    (quantity_in_stock - reserved_quantity) as available_quantity,
    last_updated
FROM rms_inventory.inventory_items
ORDER BY product_name;

-- Check low stock items (< 10 units available)
SELECT 
    product_id,
    product_name,
    (quantity_in_stock - reserved_quantity) as available_quantity
FROM rms_inventory.inventory_items
WHERE (quantity_in_stock - reserved_quantity) < 10
ORDER BY available_quantity;

-- Inventory value calculation (if you add price field)
SELECT 
    SUM(quantity_in_stock) as total_units_in_stock,
    COUNT(*) as total_products
FROM rms_inventory.inventory_items;


-- ============================================================================
-- 5. NOTIFICATION MODULE - Notifications
-- ============================================================================
-- View all notifications
SELECT 
    id,
    type,
    title,
    message,
    recipient,
    status,
    created_at,
    sent_at
FROM rms_notification.notifications
ORDER BY created_at DESC;

-- Count notifications by type
SELECT 
    type,
    COUNT(*) as count,
    SUM(CASE WHEN status = 'SENT' THEN 1 ELSE 0 END) as sent,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN status = 'FAILED' THEN 1 ELSE 0 END) as failed
FROM rms_notification.notifications
GROUP BY type;

-- Recent notifications
SELECT 
    type,
    title,
    recipient,
    status,
    created_at
FROM rms_notification.notifications
ORDER BY created_at DESC
LIMIT 10;


-- ============================================================================
-- 6. ANALYTICS MODULE - Metrics
-- ============================================================================
-- View daily metrics
SELECT 
    date,
    total_orders,
    total_revenue,
    total_items_sold,
    ROUND(total_revenue / NULLIF(total_orders, 0), 2) as avg_order_value,
    last_updated
FROM rms_analytics.order_metrics
ORDER BY date DESC;

-- Total metrics summary
SELECT 
    SUM(total_orders) as total_orders_all_time,
    SUM(total_revenue) as total_revenue_all_time,
    SUM(total_items_sold) as total_items_sold_all_time,
    ROUND(AVG(total_revenue / NULLIF(total_orders, 0)), 2) as avg_order_value
FROM rms_analytics.order_metrics;


-- ============================================================================
-- 7. EVENT FLOW VERIFICATION
-- ============================================================================
-- Trace a specific order through all modules
-- Replace 'YOUR_ORDER_ID' with an actual order ID

-- Step 1: Order in POS
SELECT * FROM rms_pos.orders WHERE order_id = 'YOUR_ORDER_ID';

-- Step 2: Events published for this order
SELECT * FROM event_publication 
WHERE event_type LIKE '%OrderAccepted%' 
AND serialized_event LIKE '%YOUR_ORDER_ID%';

-- Step 3: Inventory changes (check products from the order)
SELECT * FROM rms_inventory.inventory_items 
WHERE product_id IN (
    SELECT product_id FROM rms_pos.order_items 
    WHERE order_id = 'YOUR_ORDER_ID'
);

-- Step 4: Notifications for this order
SELECT * FROM rms_notification.notifications 
WHERE message LIKE '%YOUR_ORDER_ID%';

-- Step 5: Analytics for the order date
SELECT * FROM rms_analytics.order_metrics 
WHERE date = (
    SELECT DATE(accepted_at) FROM rms_pos.orders 
    WHERE order_id = 'YOUR_ORDER_ID'
);


-- ============================================================================
-- 8. CLEANUP (Use with caution!)
-- ============================================================================
-- Truncate all tables (for testing)
-- TRUNCATE TABLE rms_pos.order_items CASCADE;
-- TRUNCATE TABLE rms_pos.orders CASCADE;
-- TRUNCATE TABLE rms_inventory.inventory_items CASCADE;
-- TRUNCATE TABLE rms_notification.notifications CASCADE;
-- TRUNCATE TABLE rms_analytics.order_metrics CASCADE;
-- TRUNCATE TABLE event_publication CASCADE;


-- ============================================================================
-- 9. PERFORMANCE QUERIES
-- ============================================================================
-- Check table sizes
SELECT 
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname LIKE 'rms_%' OR schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;

-- Check event publication table growth
SELECT 
    DATE(publication_date) as date,
    COUNT(*) as events_published,
    SUM(CASE WHEN completion_date IS NOT NULL THEN 1 ELSE 0 END) as events_completed
FROM event_publication
GROUP BY DATE(publication_date)
ORDER BY date DESC;
