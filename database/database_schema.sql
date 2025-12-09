-- ============================================
-- MAISTO UŽSAKYMO SISTEMOS DUOMENŲ BAZĖ
-- ============================================

CREATE DATABASE IF NOT EXISTS food_delivery_system 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE food_delivery_system;

-- ============================================
-- VARTOTOJŲ LENTELĖS
-- ============================================

-- Pagrindinė vartotojų lentelė
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(20),
    registration_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    role ENUM('ADMIN', 'RESTAURANT_OWNER', 'CUSTOMER', 'DRIVER') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB;

-- Administratoriai
CREATE TABLE administrators (
    id INT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    access_level INT DEFAULT 1,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Restoranų savininkai
CREATE TABLE restaurant_owners (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    business_license VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Klientai
CREATE TABLE customers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    address TEXT,
    loyalty_points INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_loyalty_points (loyalty_points)
) ENGINE=InnoDB;

-- Vairuotojai
CREATE TABLE drivers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    vehicle_type VARCHAR(50),
    vehicle_number VARCHAR(20),
    license_number VARCHAR(50),
    current_latitude DECIMAL(10, 8),
    current_longitude DECIMAL(11, 8),
    is_available BOOLEAN DEFAULT TRUE,
    completed_deliveries INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_available (is_available)
) ENGINE=InnoDB;

-- ============================================
-- RESTORANŲ LENTELĖS
-- ============================================

CREATE TABLE restaurants (
    id INT PRIMARY KEY AUTO_INCREMENT,
    owner_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    address TEXT NOT NULL,
    phone_number VARCHAR(20),
    email VARCHAR(100),
    restaurant_type ENUM('ITALIAN', 'CHINESE', 'JAPANESE', 'FAST_FOOD', 
                         'CAFE', 'PIZZA', 'VEGETARIAN', 'OTHER') NOT NULL,
    opening_time TIME,
    closing_time TIME,
    rating DECIMAL(3, 2) DEFAULT 0.00,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES restaurant_owners(id) ON DELETE CASCADE,
    INDEX idx_restaurant_type (restaurant_type),
    INDEX idx_rating (rating),
    INDEX idx_active (is_active)
) ENGINE=InnoDB;

-- Patiekalai
CREATE TABLE dishes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    restaurant_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    base_price DECIMAL(10, 2) NOT NULL,
    category ENUM('APPETIZER', 'MAIN_COURSE', 'DESSERT', 'DRINK', 'SIDE_DISH') NOT NULL,
    ingredients TEXT,
    is_available BOOLEAN DEFAULT TRUE,
    preparation_time INT, -- minutes
    image_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_category (category),
    INDEX idx_available (is_available)
) ENGINE=InnoDB;

-- ============================================
-- UŽSAKYMŲ LENTELĖS
-- ============================================

CREATE TABLE orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    restaurant_id INT NOT NULL,
    driver_id INT,
    total_price DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'PREPARING', 'READY_FOR_PICKUP', 
                'PICKED_UP', 'IN_DELIVERY', 'COMPLETED', 'CANCELLED') 
                DEFAULT 'PENDING',
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    delivery_address TEXT NOT NULL,
    special_instructions TEXT,
    payment_method ENUM('CASH', 'CARD', 'MOBILE_PAYMENT') NOT NULL,
    price_modifier DECIMAL(5, 2) DEFAULT 1.00,
    loyalty_points_used INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    FOREIGN KEY (driver_id) REFERENCES drivers(id) ON DELETE SET NULL,
    INDEX idx_customer (customer_id),
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_driver (driver_id),
    INDEX idx_status (status),
    INDEX idx_order_date (order_date)
) ENGINE=InnoDB;

-- Užsakymo eilutės (order items)
CREATE TABLE order_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    dish_id INT NOT NULL,
    quantity INT NOT NULL,
    price_at_order DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dishes(id) ON DELETE RESTRICT,
    INDEX idx_order (order_id)
) ENGINE=InnoDB;

-- ============================================
-- SUSIRAŠINĖJIMO LENTELĖ
-- ============================================

CREATE TABLE messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    sender_id INT NOT NULL,
    content TEXT NOT NULL,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_order (order_id),
    INDEX idx_sender (sender_id),
    INDEX idx_timestamp (timestamp)
) ENGINE=InnoDB;

-- ============================================
-- ATSILIEPIMŲ LENTELĖ
-- ============================================

CREATE TABLE reviews (
    id INT PRIMARY KEY AUTO_INCREMENT,
    reviewer_id INT NOT NULL,
    reviewee_id INT,
    restaurant_id INT,
    order_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    response TEXT,
    review_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewee_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_order (order_id),
    INDEX idx_rating (rating)
) ENGINE=InnoDB;

-- ============================================
-- KAINŲ MODIFIKATORIAI (Dinaminės kainos)
-- ============================================

CREATE TABLE price_modifiers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 
                     'FRIDAY', 'SATURDAY', 'SUNDAY'),
    modifier_percentage DECIMAL(5, 2) NOT NULL, -- 1.20 = 20% increase, 0.80 = 20% decrease
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_active (is_active)
) ENGINE=InnoDB;

-- Ryšys tarp modifikatorių ir restoranų
CREATE TABLE restaurant_price_modifiers (
    restaurant_id INT NOT NULL,
    price_modifier_id INT NOT NULL,
    PRIMARY KEY (restaurant_id, price_modifier_id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    FOREIGN KEY (price_modifier_id) REFERENCES price_modifiers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================
-- LOJALUMO PROGRAMA
-- ============================================

CREATE TABLE loyalty_programs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT UNIQUE NOT NULL,
    points_balance INT DEFAULT 0,
    total_points_earned INT DEFAULT 0,
    membership_level ENUM('BRONZE', 'SILVER', 'GOLD', 'PLATINUM') DEFAULT 'BRONZE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    INDEX idx_membership (membership_level)
) ENGINE=InnoDB;

-- Taškų istorija
CREATE TABLE loyalty_transactions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    loyalty_program_id INT NOT NULL,
    order_id INT,
    points_change INT NOT NULL, -- positive for earning, negative for spending
    transaction_type ENUM('EARNED', 'REDEEMED', 'EXPIRED', 'ADJUSTED') NOT NULL,
    transaction_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    description TEXT,
    FOREIGN KEY (loyalty_program_id) REFERENCES loyalty_programs(id) ON DELETE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
    INDEX idx_loyalty_program (loyalty_program_id),
    INDEX idx_transaction_date (transaction_date)
) ENGINE=InnoDB;

-- ============================================
-- TESTINIAI DUOMENYS
-- ============================================

-- Administratorius (password: admin123)
INSERT INTO users (username, password_hash, email, phone_number, role) 
VALUES ('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 
        'admin@fooddelivery.lt', '+37060000001', 'ADMIN');

INSERT INTO administrators (user_id, access_level) 
VALUES (LAST_INSERT_ID(), 3);

-- Restorano savininkas (password: owner123)
INSERT INTO users (username, password_hash, email, phone_number, role) 
VALUES ('pizzaowner', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 
        'owner@pizzaplace.lt', '+37060000002', 'RESTAURANT_OWNER');

INSERT INTO restaurant_owners (user_id, business_license) 
VALUES (LAST_INSERT_ID(), 'LIC-2024-001');

-- Restorano sukūrimas
INSERT INTO restaurants (owner_id, name, description, address, phone_number, 
                         email, restaurant_type, opening_time, closing_time, rating)
VALUES (1, 'Pizza Place', 'Geriausios picos Vilniuje', 
        'Gedimino pr. 1, Vilnius', '+37061111111', 
        'info@pizzaplace.lt', 'PIZZA', '10:00:00', '23:00:00', 4.5);

-- Patiekalai
INSERT INTO dishes (restaurant_id, name, description, base_price, category, 
                    ingredients, is_available, preparation_time)
VALUES 
    (1, 'Margarita', 'Klasikinė pica su pomidorais ir mocarela', 8.99, 
     'MAIN_COURSE', 'Tešla, pomidorų padažas, mocarela, bazilikas', TRUE, 20),
    (1, 'Pepperoni', 'Aštri pica su pepperoni dešra', 10.99, 
     'MAIN_COURSE', 'Tešla, pomidorų padažas, mocarela, pepperoni', TRUE, 20),
    (1, 'Coca Cola', 'Gaivinantis gėrimas', 2.50, 
     'DRINK', 'Coca Cola 0.5L', TRUE, 2);

-- Klientas (password: customer123)
INSERT INTO users (username, password_hash, email, phone_number, role) 
VALUES ('customer1', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 
        'customer@email.lt', '+37060000003', 'CUSTOMER');

INSERT INTO customers (user_id, first_name, last_name, address, loyalty_points) 
VALUES (LAST_INSERT_ID(), 'Jonas', 'Jonaitis', 'Vilniaus g. 10, Vilnius', 50);

-- Lojalumo programa klientui
INSERT INTO loyalty_programs (customer_id, points_balance, total_points_earned, membership_level)
VALUES (1, 50, 50, 'BRONZE');

-- Vairuotojas (password: driver123)
INSERT INTO users (username, password_hash, email, phone_number, role) 
VALUES ('driver1', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 
        'driver@delivery.lt', '+37060000004', 'DRIVER');

INSERT INTO drivers (user_id, first_name, last_name, vehicle_type, vehicle_number, 
                     license_number, is_available, completed_deliveries)
VALUES (LAST_INSERT_ID(), 'Petras', 'Petraitis', 'Motorcycle', 'ABC123', 
        'DL123456', TRUE, 150);

-- Kainų modifikatoriai (dinaminės kainos)
INSERT INTO price_modifiers (name, start_time, end_time, day_of_week, 
                              modifier_percentage, is_active)
VALUES 
    ('Lunch Rush', '12:00:00', '14:00:00', NULL, 1.20, TRUE),
    ('Dinner Rush', '18:00:00', '21:00:00', NULL, 1.25, TRUE),
    ('Late Night Discount', '23:00:00', '02:00:00', NULL, 0.85, TRUE),
    ('Weekend Premium', '19:00:00', '23:00:00', 'SATURDAY', 1.30, TRUE);

-- Susieti modifikatorius su restoranu
INSERT INTO restaurant_price_modifiers (restaurant_id, price_modifier_id)
VALUES (1, 1), (1, 2), (1, 3), (1, 4);
