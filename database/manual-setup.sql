-- Manual Database Setup for Museum Ticketing System
-- Run these commands in MySQL Workbench or MySQL Command Line

-- Step 1: Create database
CREATE DATABASE IF NOT EXISTS museum_ticketing;

-- Step 2: Use the database
USE museum_ticketing;

-- Step 3: Create tables first
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    type ENUM('GENERAL_ENTRY', 'SPECIAL_EXHIBITION', 'GUIDED_TOUR', 'WORKSHOP', 'EVENT') NOT NULL,
    available_quantity INT NOT NULL,
    max_quantity_per_booking INT DEFAULT 10,
    valid_from TIMESTAMP NULL,
    valid_until TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(50) UNIQUE NOT NULL,
    user_id BIGINT,
    total_amount DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'PENDING',
    payment_status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'REFUNDED') DEFAULT 'PENDING',
    payment_transaction_id VARCHAR(100),
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    visit_date TIMESTAMP,
    customer_name VARCHAR(100),
    customer_email VARCHAR(100),
    customer_phone VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS booking_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    ticket_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    FOREIGN KEY (ticket_id) REFERENCES tickets(id)
);

CREATE TABLE IF NOT EXISTS chat_conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    user_id BIGINT,
    status ENUM('ACTIVE', 'COMPLETED', 'ABANDONED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    language VARCHAR(10) DEFAULT 'en',
    current_intent VARCHAR(50),
    context_data TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    type ENUM('USER', 'BOT', 'SYSTEM') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    intent VARCHAR(50),
    confidence DOUBLE,
    FOREIGN KEY (conversation_id) REFERENCES chat_conversations(id) ON DELETE CASCADE
);

-- Step 4: Insert sample data
-- Sample users
INSERT INTO users (username, email, password, full_name, role, created_at) VALUES
('admin', 'admin@museum.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Museum Administrator', 'ADMIN', NOW()),
('demo_user', 'demo@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Demo User', 'USER', NOW());

-- Sample tickets
INSERT INTO tickets (name, description, price, type, available_quantity, max_quantity_per_booking, active) VALUES
('General Admission', 'Access to all permanent exhibitions and galleries', 15.00, 'GENERAL_ENTRY', 500, 10, true),
('Special Exhibition: Space Exploration', 'Exclusive access to our space exploration exhibition', 25.00, 'SPECIAL_EXHIBITION', 200, 8, true),
('Guided Tour', 'Professional guided tour of the museum highlights', 35.00, 'GUIDED_TOUR', 50, 6, true),
('Science Workshop for Kids', 'Interactive science workshop for children aged 6-12', 20.00, 'WORKSHOP', 30, 4, true),
('Evening Lecture Series', 'Monthly evening lectures by renowned scientists', 12.00, 'EVENT', 100, 5, true),
('Family Package', 'Admission for 2 adults and 2 children', 45.00, 'GENERAL_ENTRY', 100, 2, true),
('Student Discount', 'Discounted admission for students with valid ID', 10.00, 'GENERAL_ENTRY', 200, 8, true),
('Senior Citizen', 'Discounted admission for visitors 65+', 12.00, 'GENERAL_ENTRY', 150, 6, true);

-- Sample booking for demonstration
INSERT INTO bookings (booking_reference, user_id, total_amount, status, payment_status, booking_date, visit_date, customer_name, customer_email, customer_phone) VALUES
('BOOK-001-2024', 2, 30.00, 'CONFIRMED', 'COMPLETED', NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY), 'John Doe', 'john.doe@example.com', '+1234567890');

-- Sample booking items
INSERT INTO booking_items (booking_id, ticket_id, quantity, unit_price, total_price) VALUES
(1, 1, 2, 15.00, 30.00);

-- Update ticket availability after booking
UPDATE tickets SET available_quantity = available_quantity - 2 WHERE id = 1;

-- Verification queries
SELECT 'Database setup completed!' as Status;
SELECT COUNT(*) as 'Total Tables' FROM information_schema.tables WHERE table_schema = 'museum_ticketing';
SELECT COUNT(*) as 'Sample Tickets' FROM tickets;
SELECT COUNT(*) as 'Sample Users' FROM users;