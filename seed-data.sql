-- ============================================================================
-- Spring Modulith RMS POS System - Data Seeding Script
-- ============================================================================
-- This script seeds initial data for all modules
-- Run this AFTER the application has created the schemas and tables
-- ============================================================================

-- ============================================================================
-- 1. INVENTORY MODULE - Seed Initial Products
-- ============================================================================

-- Clear existing data (optional - use with caution!)
-- TRUNCATE TABLE rms_inventory.inventory_items CASCADE;

-- Insert initial inventory items
INSERT INTO rms_inventory.inventory_items (id, product_id, product_name, quantity_in_stock, reserved_quantity, last_updated)
VALUES 
    -- Main Dishes
    (gen_random_uuid(), 'PROD-001', 'Classic Burger', 100, 0, NOW()),
    (gen_random_uuid(), 'PROD-002', 'Margherita Pizza', 50, 0, NOW()),
    (gen_random_uuid(), 'PROD-003', 'Spaghetti Carbonara', 75, 0, NOW()),
    (gen_random_uuid(), 'PROD-004', 'Caesar Salad', 30, 0, NOW()),
    (gen_random_uuid(), 'PROD-005', 'Grilled Chicken', 60, 0, NOW()),
    
    -- Beverages
    (gen_random_uuid(), 'PROD-006', 'Coca Cola', 200, 0, NOW()),
    (gen_random_uuid(), 'PROD-007', 'Orange Juice', 150, 0, NOW()),
    (gen_random_uuid(), 'PROD-008', 'Iced Coffee', 80, 0, NOW()),
    (gen_random_uuid(), 'PROD-009', 'Mineral Water', 300, 0, NOW()),
    
    -- Desserts
    (gen_random_uuid(), 'PROD-010', 'Chocolate Cake', 40, 0, NOW()),
    (gen_random_uuid(), 'PROD-011', 'Ice Cream Sundae', 60, 0, NOW()),
    (gen_random_uuid(), 'PROD-012', 'Tiramisu', 35, 0, NOW()),
    
    -- Sides
    (gen_random_uuid(), 'PROD-013', 'French Fries', 120, 0, NOW()),
    (gen_random_uuid(), 'PROD-014', 'Onion Rings', 90, 0, NOW()),
    (gen_random_uuid(), 'PROD-015', 'Garlic Bread', 70, 0, NOW())
ON CONFLICT (product_id) DO NOTHING;

-- Verify inventory seeding
SELECT 
    product_id, 
    product_name, 
    quantity_in_stock, 
    (quantity_in_stock - reserved_quantity) as available_quantity
FROM rms_inventory.inventory_items
ORDER BY product_id;


-- ============================================================================
-- 2. POS MODULE - Seed Sample Orders (Optional)
-- ============================================================================

-- Note: Orders are typically created via API, but you can seed historical data

-- Sample Order 1
DO $$
DECLARE
    v_order_id UUID := gen_random_uuid();
BEGIN
    -- Insert order
    INSERT INTO rms_pos.orders (order_id, customer_name, status, created_at, accepted_at)
    VALUES (v_order_id, 'John Doe', 'COMPLETED', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days');
    
    -- Insert order items
    INSERT INTO rms_pos.order_items (id, order_id, product_id, product_name, quantity, unit_price)
    VALUES 
        (gen_random_uuid(), v_order_id, 'PROD-001', 'Classic Burger', 2, 9.99),
        (gen_random_uuid(), v_order_id, 'PROD-006', 'Coca Cola', 2, 2.50),
        (gen_random_uuid(), v_order_id, 'PROD-013', 'French Fries', 1, 3.99);
END $$;

-- Sample Order 2
DO $$
DECLARE
    v_order_id UUID := gen_random_uuid();
BEGIN
    INSERT INTO rms_pos.orders (order_id, customer_name, status, created_at, accepted_at)
    VALUES (v_order_id, 'Jane Smith', 'COMPLETED', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day');
    
    INSERT INTO rms_pos.order_items (id, order_id, product_id, product_name, quantity, unit_price)
    VALUES 
        (gen_random_uuid(), v_order_id, 'PROD-002', 'Margherita Pizza', 1, 12.99),
        (gen_random_uuid(), v_order_id, 'PROD-004', 'Caesar Salad', 1, 6.99),
        (gen_random_uuid(), v_order_id, 'PROD-007', 'Orange Juice', 2, 3.50);
END $$;

-- Sample Order 3
DO $$
DECLARE
    v_order_id UUID := gen_random_uuid();
BEGIN
    INSERT INTO rms_pos.orders (order_id, customer_name, status, created_at, accepted_at)
    VALUES (v_order_id, 'Bob Johnson', 'ACCEPTED', NOW() - INTERVAL '1 hour', NOW() - INTERVAL '1 hour');
    
    INSERT INTO rms_pos.order_items (id, order_id, product_id, product_name, quantity, unit_price)
    VALUES 
        (gen_random_uuid(), v_order_id, 'PROD-005', 'Grilled Chicken', 1, 14.99),
        (gen_random_uuid(), v_order_id, 'PROD-003', 'Spaghetti Carbonara', 1, 11.99),
        (gen_random_uuid(), v_order_id, 'PROD-008', 'Iced Coffee', 2, 4.50);
END $$;

-- Verify orders seeding
SELECT 
    o.order_id,
    o.customer_name,
    o.status,
    COUNT(oi.id) as item_count,
    SUM(oi.quantity * oi.unit_price) as total_amount
FROM rms_pos.orders o
LEFT JOIN rms_pos.order_items oi ON o.order_id = oi.order_id
GROUP BY o.order_id, o.customer_name, o.status
ORDER BY o.created_at DESC;


-- ============================================================================
-- 3. NOTIFICATION MODULE - Seed Sample Notifications (Optional)
-- ============================================================================

-- Sample notifications (typically created by event listeners)
INSERT INTO rms_notification.notifications (id, type, title, message, recipient, status, created_at, sent_at)
VALUES 
    (gen_random_uuid(), 'ORDER_ACCEPTED', 'Order Accepted', 
     'Your order has been accepted and is being prepared.', 
     'john.doe@example.com', 'SENT', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
    
    (gen_random_uuid(), 'ORDER_ACCEPTED', 'Order Accepted', 
     'Your order has been accepted and is being prepared.', 
     'jane.smith@example.com', 'SENT', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),
    
    (gen_random_uuid(), 'INVENTORY_LOW_STOCK', 'Low Stock Alert', 
     'Product Caesar Salad is running low. Current stock: 8 units', 
     'inventory-manager@rms.com', 'SENT', NOW() - INTERVAL '3 hours', NOW() - INTERVAL '3 hours'),
    
    (gen_random_uuid(), 'ORDER_ACCEPTED', 'Order Accepted', 
     'Your order has been accepted and is being prepared.', 
     'bob.johnson@example.com', 'SENT', NOW() - INTERVAL '1 hour', NOW() - INTERVAL '1 hour')
ON CONFLICT DO NOTHING;

-- Verify notifications seeding
SELECT type, COUNT(*) as count, status
FROM rms_notification.notifications
GROUP BY type, status
ORDER BY type;


-- ============================================================================
-- 4. ANALYTICS MODULE - Seed Sample Metrics (Optional)
-- ============================================================================

-- Sample daily metrics (typically created by event listeners)
INSERT INTO rms_analytics.order_metrics (id, date, total_orders, total_revenue, total_items_sold, last_updated)
VALUES 
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '7 days', 15, 245.50, 42, NOW()),
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '6 days', 18, 298.75, 51, NOW()),
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '5 days', 12, 189.30, 35, NOW()),
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '4 days', 22, 356.80, 63, NOW()),
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '3 days', 20, 312.45, 58, NOW()),
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '2 days', 16, 267.90, 47, NOW()),
    (gen_random_uuid(), CURRENT_DATE - INTERVAL '1 day', 19, 301.25, 55, NOW()),
    (gen_random_uuid(), CURRENT_DATE, 5, 87.50, 14, NOW())
ON CONFLICT (date) DO UPDATE SET
    total_orders = EXCLUDED.total_orders,
    total_revenue = EXCLUDED.total_revenue,
    total_items_sold = EXCLUDED.total_items_sold,
    last_updated = EXCLUDED.last_updated;

-- Verify analytics seeding
SELECT 
    date,
    total_orders,
    total_revenue,
    total_items_sold,
    ROUND(total_revenue / NULLIF(total_orders, 0), 2) as avg_order_value
FROM rms_analytics.order_metrics
ORDER BY date DESC;


-- ============================================================================
-- 5. VERIFICATION QUERIES
-- ============================================================================

-- Check all seeded data
SELECT 'Inventory Items' as module, COUNT(*) as count FROM rms_inventory.inventory_items
UNION ALL
SELECT 'Orders', COUNT(*) FROM rms_pos.orders
UNION ALL
SELECT 'Order Items', COUNT(*) FROM rms_pos.order_items
UNION ALL
SELECT 'Notifications', COUNT(*) FROM rms_notification.notifications
UNION ALL
SELECT 'Analytics Metrics', COUNT(*) FROM rms_analytics.order_metrics;


-- ============================================================================
-- 6. CLEANUP SCRIPT (Use with caution!)
-- ============================================================================

-- Uncomment to clear all data
/*
TRUNCATE TABLE rms_pos.order_items CASCADE;
TRUNCATE TABLE rms_pos.orders CASCADE;
TRUNCATE TABLE rms_inventory.inventory_items CASCADE;
TRUNCATE TABLE rms_notification.notifications CASCADE;
TRUNCATE TABLE rms_analytics.order_metrics CASCADE;
TRUNCATE TABLE event_publication CASCADE;
*/


-- ============================================================================
-- 7. USEFUL QUERIES FOR TESTING
-- ============================================================================

-- Get products with low stock (< 50 units)
SELECT product_id, product_name, quantity_in_stock
FROM rms_inventory.inventory_items
WHERE quantity_in_stock < 50
ORDER BY quantity_in_stock;

-- Get today's orders
SELECT o.*, 
       (SELECT SUM(oi.quantity * oi.unit_price) 
        FROM rms_pos.order_items oi 
        WHERE oi.order_id = o.order_id) as total_amount
FROM rms_pos.orders o
WHERE DATE(o.created_at) = CURRENT_DATE;

-- Get recent notifications
SELECT * FROM rms_notification.notifications
ORDER BY created_at DESC
LIMIT 10;

-- Get weekly analytics summary
SELECT 
    SUM(total_orders) as weekly_orders,
    SUM(total_revenue) as weekly_revenue,
    AVG(total_revenue / NULLIF(total_orders, 0)) as avg_order_value
FROM rms_analytics.order_metrics
WHERE date >= CURRENT_DATE - INTERVAL '7 days';
