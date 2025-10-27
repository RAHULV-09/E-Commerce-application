DROP DATABASE IF EXISTS ecommerce_new_db;
CREATE DATABASE ecommerce_new_db;
USE ecommerce_new_db;

DROP TABLE IF EXISTS new_addresses;
DROP TABLE IF EXISTS new_payments;
DROP TABLE IF EXISTS new_order_items;
DROP TABLE IF EXISTS new_orders;
DROP TABLE IF EXISTS new_cart_items;
DROP TABLE IF EXISTS new_cart;
DROP TABLE IF EXISTS new_products;
DROP TABLE IF EXISTS new_categories;
DROP TABLE IF EXISTS new_users;

CREATE TABLE new_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    uname VARCHAR(50) UNIQUE NOT NULL,
    pwd VARCHAR(100) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    role ENUM('customer','admin') DEFAULT 'customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE new_categories (
    cat_id INT AUTO_INCREMENT PRIMARY KEY,
    cat_name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE new_products (
    prod_id INT AUTO_INCREMENT PRIMARY KEY,
    cat_id INT,
    prod_name VARCHAR(150) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_qty INT DEFAULT 0,
    image_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES new_categories(cat_id)
);

CREATE TABLE new_cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES new_users(id)
);

CREATE TABLE new_cart_items (
    cart_item_id INT AUTO_INCREMENT PRIMARY KEY,
    cart_id INT NOT NULL,
    prod_id INT NOT NULL,
    quantity INT DEFAULT 1,
    FOREIGN KEY (cart_id) REFERENCES new_cart(cart_id),
    FOREIGN KEY (prod_id) REFERENCES new_products(prod_id)
);

CREATE TABLE new_orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amt DECIMAL(10,2) NOT NULL,
    status ENUM('Pending','Shipped','Delivered','Cancelled') DEFAULT 'Pending',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES new_users(id)
);

CREATE TABLE new_order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    prod_id INT NOT NULL,
    quantity INT DEFAULT 1,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES new_orders(order_id),
    FOREIGN KEY (prod_id) REFERENCES new_products(prod_id)
);

CREATE TABLE new_payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    pay_method ENUM('Credit Card','Debit Card','UPI','Net Banking','COD') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    pay_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('Success','Failed','Pending') DEFAULT 'Pending',
    FOREIGN KEY (order_id) REFERENCES new_orders(order_id)
);

CREATE TABLE new_addresses (
    address_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    addr_line1 VARCHAR(255) NOT NULL,
    addr_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100),
    postal_code VARCHAR(10),
    country VARCHAR(100) DEFAULT 'India',
    phone VARCHAR(15),
    FOREIGN KEY (user_id) REFERENCES new_users(id)
);

INSERT INTO new_users (uname, pwd, full_name, email, role)
VALUES 
('superadmin', 'pass123', 'Super Admin', 'superadmin@example.com', 'admin'),
('john_doe', 'mypassword', 'John Doe', 'john@example.com', 'customer');

INSERT INTO new_categories (cat_name, description)
VALUES
('Tech Gadgets', 'All kinds of electronic gadgets'),
('Apparel', 'Clothes for men and women'),
('Books & Media', 'Books, comics, and magazines');

INSERT INTO new_products (cat_id, prod_name, description, price, stock_qty)
VALUES
(1, 'Smartwatch', 'Waterproof smartwatch with heart rate monitor', 4999.00, 15),
(2, 'Jeans', 'Denim jeans for men', 1200.00, 40),
(3, 'Fiction Novel', 'Bestselling fiction book', 350.00, 25);
