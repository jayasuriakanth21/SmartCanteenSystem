-- Smart Canteen Management System
-- Target: MySQL Community Server 8.0.16+ (CHECK constraints are enforced from 8.0.16)
-- Run this entire script in MySQL Workbench.

CREATE DATABASE IF NOT EXISTS smart_canteen
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE smart_canteen;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    username VARCHAR(40) NOT NULL,
    password_salt CHAR(32) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    role VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_phone (phone),
    UNIQUE KEY uq_users_username (username),
    KEY idx_users_role (role),
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS food_items (
    food_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    food_type VARCHAR(10) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    is_available TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (food_id),
    UNIQUE KEY uq_food_name_category (name, category),
    KEY idx_food_available (is_available),
    KEY idx_food_category (category),
    CONSTRAINT chk_food_type CHECK (food_type IN ('VEG', 'NON_VEG')),
    CONSTRAINT chk_food_price CHECK (price > 0),
    CONSTRAINT chk_food_available CHECK (is_available IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    order_id BIGINT NOT NULL AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT',
    PRIMARY KEY (order_id),
    KEY idx_orders_customer_date (customer_id, order_date),
    KEY idx_orders_status_date (order_status, order_date),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
      REFERENCES users (user_id) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT chk_orders_total CHECK (total_amount >= 0),
    CONSTRAINT chk_orders_status CHECK (order_status IN
      ('PENDING_PAYMENT', 'PAYMENT_FAILED', 'PLACED', 'PREPARING', 'READY', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    food_id INT NOT NULL,
    food_name_snapshot VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_item_id),
    UNIQUE KEY uq_order_food (order_id, food_id),
    KEY idx_order_items_food (food_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
      REFERENCES orders (order_id) ON UPDATE RESTRICT ON DELETE CASCADE,
    CONSTRAINT fk_order_items_food FOREIGN KEY (food_id)
      REFERENCES food_items (food_id) ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT chk_order_item_quantity CHECK (quantity > 0),
    CONSTRAINT chk_order_item_price CHECK (unit_price > 0),
    CONSTRAINT chk_order_item_subtotal CHECK (subtotal >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    payment_method VARCHAR(10) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    transaction_ref VARCHAR(80) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (payment_id),
    UNIQUE KEY uq_payments_order (order_id),
    KEY idx_payments_status_paid_at (payment_status, paid_at),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id)
      REFERENCES orders (order_id) ON UPDATE RESTRICT ON DELETE CASCADE,
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CASH', 'UPI')),
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT chk_payment_status CHECK (payment_status IN ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED'))
) ENGINE=InnoDB;

-- Demo menu. The unique key makes this seed section safe to run again.
INSERT INTO food_items (name, category, food_type, price, is_available) VALUES
  ('Idli', 'Breakfast', 'VEG', 30.00, 1),
  ('Dosa', 'Breakfast', 'VEG', 50.00, 1),
  ('Pongal', 'Breakfast', 'VEG', 40.00, 1),
  ('Poori', 'Breakfast', 'VEG', 45.00, 1),
  ('Meals', 'Main Course', 'VEG', 90.00, 1),
  ('Fried Rice', 'Main Course', 'VEG', 110.00, 1),
  ('Tea', 'Beverage', 'VEG', 12.00, 1),
  ('Coffee', 'Beverage', 'VEG', 18.00, 1),
  ('Chicken Fried Rice', 'Main Course', 'NON_VEG', 145.00, 1)
ON DUPLICATE KEY UPDATE
  food_type = VALUES(food_type), price = VALUES(price), is_available = VALUES(is_available);

-- Verify setup:
SHOW TABLES;
SELECT food_id, name, category, food_type, price, is_available FROM food_items ORDER BY food_id;
