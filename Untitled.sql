
-- =========================================
-- 1. CREATE DATABASE
-- =========================================

CREATE DATABASE IF NOT EXISTS meki_db;

USE meki_db;

-- =========================================
-- 2. CATEGORIES TABLE
-- =========================================

CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- =========================================
-- 3. PRODUCTS TABLE
-- =========================================

CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT,
    product_name VARCHAR(150) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    image_path VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_products_categories
        FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
        ON DELETE SET NULL,

    CONSTRAINT chk_product_price CHECK (price >= 0),
    CONSTRAINT chk_product_stock CHECK (stock_quantity >= 0)
);

-- =========================================
-- 4. ADMINS TABLE
-- =========================================

CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- 5. CUSTOMERS TABLE
-- =========================================

CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(100),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- 6. ORDERS TABLE
-- =========================================

CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    payment_method VARCHAR(50),
    order_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    CONSTRAINT fk_orders_customers
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE SET NULL
);

-- =========================================
-- 7. ORDER ITEMS TABLE
-- =========================================

CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_order_items_orders
        FOREIGN KEY (order_id)
        REFERENCES orders(order_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_order_items_products
        FOREIGN KEY (product_id)
        REFERENCES products(product_id),

    CONSTRAINT chk_order_quantity CHECK (quantity > 0)
);

-- =========================================
-- 8. INSERT PRODUCT CATEGORIES
-- =========================================

INSERT INTO categories (category_name, description)
VALUES
('Electronics', 'Electronic devices and gadgets'),
('Accessories', 'Fashion and personal accessories'),
('Beauty', 'Beauty and cosmetic products'),
('Furniture', 'Home and office furniture'),
('Lighting', 'Lighting products');

-- =========================================
-- 9. INSERT SAMPLE PRODUCTS
-- Prices are based on your current UI demo data.
-- =========================================

INSERT INTO products
(category_id, product_name, price, stock_quantity)
VALUES
(1, 'Headphones JBL', 703.00, 10),
(1, 'Smart watch', 837.00, 10),
(2, 'Sun glasses', 459.00, 10),
(3, 'Eye shadows', 423.00, 10),
(3, 'Eyelash', 902.00, 10),
(4, 'Gold side table', 390.00, 10),
(4, 'Lawson sofa', 902.00, 10),
(5, 'Desk lamp', 85.00, 10);

-- =========================================
-- 10. CHECK DATABASE
-- =========================================

SHOW TABLES;

SELECT * FROM categories;
SELECT * FROM products;
