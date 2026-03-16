-- COMPLETE DATABASE SETUP FOR MUSEUM TICKETING SYSTEM
-- Execute this entire file in MySQL Workbench

-- Create database
CREATE DATABASE IF NOT EXISTS museum_ticketing;
USE museum_ticketing;

-- ============================================
-- CREATE ALL TABLES
-- ============================================

-- Users table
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

-- Tickets table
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

-- Museums table
CREATE TABLE IF NOT EXISTS museums (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    open_time VARCHAR(50),
    close_time VARCHAR(50),
    closed_day VARCHAR(50),
    adult_price INT,
    child_price INT,
    contact VARCHAR(50)
);

-- Museum shows table
CREATE TABLE IF NOT EXISTS museum_shows (
    museum_id BIGINT NOT NULL,
    show_name VARCHAR(255) NOT NULL,
    FOREIGN KEY (museum_id) REFERENCES museums(id) ON DELETE CASCADE
);

-- Museum facilities table
CREATE TABLE IF NOT EXISTS museum_facilities (
    museum_id BIGINT NOT NULL,
    facility_name VARCHAR(255) NOT NULL,
    FOREIGN KEY (museum_id) REFERENCES museums(id) ON DELETE CASCADE
);

-- Bookings table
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

-- Booking items table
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

-- Chat conversations table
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

-- Chat messages table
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

-- ============================================
-- INSERT SAMPLE DATA
-- ============================================

-- Sample users
INSERT IGNORE INTO users (username, email, password, full_name, role, created_at) VALUES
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

-- ============================================
-- INSERT 50 INDIAN MUSEUMS
-- ============================================

INSERT INTO museums (name, city, open_time, close_time, closed_day, adult_price, child_price, contact) VALUES
('National Museum', 'Delhi', '10:00 AM', '6:00 PM', 'Monday', 20, 10, '011-23019272'),
('Indian Museum', 'Kolkata', '10:00 AM', '5:00 PM', 'Monday', 50, 25, '033-22869917'),
('Chhatrapati Shivaji Maharaj Vastu Sangrahalaya', 'Mumbai', '10:15 AM', '6:00 PM', 'Wednesday', 85, 40, '022-22844484'),
('Government Museum', 'Chennai', '9:30 AM', '5:00 PM', 'Friday', 15, 10, '044-28193238'),
('Salar Jung Museum', 'Hyderabad', '10:00 AM', '5:00 PM', 'Friday', 50, 10, '040-24521211'),
('National Science Centre', 'Delhi', '10:00 AM', '5:30 PM', 'Monday', 60, 30, '011-23371893'),
('Nehru Science Centre', 'Mumbai', '10:00 AM', '6:00 PM', 'Monday', 35, 15, '022-24920482'),
('Visvesvaraya Industrial and Technological Museum', 'Bangalore', '10:00 AM', '5:30 PM', 'Monday', 60, 30, '080-22260725'),
('Birla Industrial and Technological Museum', 'Kolkata', '10:00 AM', '5:30 PM', 'Monday', 40, 20, '033-22237251'),
('Science City', 'Kolkata', '9:00 AM', '8:00 PM', 'None', 60, 40, '033-23577121'),
('Regional Science Centre', 'Bhopal', '10:00 AM', '6:00 PM', 'Monday', 30, 15, '0755-2557998'),
('Napier Museum', 'Thiruvananthapuram', '10:00 AM', '4:45 PM', 'Monday & Wednesday', 20, 10, '0471-2318294'),
('Albert Hall Museum', 'Jaipur', '9:00 AM', '5:00 PM', 'None', 40, 20, '0141-2608055'),
('City Palace Museum', 'Jaipur', '9:30 AM', '5:00 PM', 'None', 200, 100, '0141-4088888'),
('National Rail Museum', 'Delhi', '10:00 AM', '5:00 PM', 'Monday', 50, 10, '011-26881816'),
('Calico Museum of Textiles', 'Ahmedabad', '10:30 AM', '12:30 PM', 'Wednesday', 0, 0, '079-22868172'),
('Dr. Bhau Daji Lad Museum', 'Mumbai', '10:00 AM', '5:30 PM', 'Wednesday', 10, 5, '022-23731234'),
('National Gallery of Modern Art', 'Delhi', '10:00 AM', '5:00 PM', 'Monday', 20, 10, '011-23382835'),
('National Gallery of Modern Art', 'Mumbai', '11:00 AM', '6:00 PM', 'Monday', 20, 10, '022-22883989'),
('National Gallery of Modern Art', 'Bangalore', '10:00 AM', '5:00 PM', 'Monday', 20, 10, '080-22342338'),
('Patna Museum', 'Patna', '10:30 AM', '4:30 PM', 'Monday', 15, 5, '0612-2235732'),
('State Museum', 'Bhopal', '10:00 AM', '5:00 PM', 'Monday', 10, 5, '0755-2661380'),
('State Museum', 'Lucknow', '10:30 AM', '4:30 PM', 'Monday', 10, 5, '0522-2207895'),
('Odisha State Museum', 'Bhubaneswar', '10:00 AM', '5:00 PM', 'Monday', 10, 5, '0674-2432109'),
('Mysore Palace Museum', 'Mysore', '10:00 AM', '5:30 PM', 'None', 70, 30, '0821-2421051'),
('Kelkar Museum', 'Pune', '9:30 AM', '5:30 PM', 'None', 50, 25, '020-26372101'),
('Raja Dinkar Kelkar Museum', 'Pune', '10:00 AM', '5:30 PM', 'Wednesday', 50, 25, '020-26372101'),
('Tribal Museum', 'Bhopal', '11:00 AM', '6:00 PM', 'Monday', 20, 10, '0755-2661350'),
('Crafts Museum', 'Delhi', '10:00 AM', '5:00 PM', 'Monday', 0, 0, '011-23371641'),
('Sulabh International Museum of Toilets', 'Delhi', '10:00 AM', '5:00 PM', 'Sunday', 0, 0, '011-25052248'),
('Shankar''s International Dolls Museum', 'Delhi', '10:00 AM', '5:30 PM', 'Monday', 10, 5, '011-23316970'),
('National Handicrafts and Handlooms Museum', 'Delhi', '10:00 AM', '5:00 PM', 'Monday', 0, 0, '011-23371641'),
('Indira Gandhi Memorial Museum', 'Delhi', '9:30 AM', '4:45 PM', 'Monday', 0, 0, '011-23019094'),
('Gandhi Smriti', 'Delhi', '10:00 AM', '5:00 PM', 'Monday', 0, 0, '011-23012843'),
('National Museum of Natural History', 'Delhi', '10:00 AM', '5:00 PM', 'Monday', 10, 5, '011-24619849'),
('Nehru Memorial Museum and Library', 'Delhi', '9:00 AM', '5:30 PM', 'Monday', 0, 0, '011-23014734'),
('Archaeological Museum', 'Delhi', '10:00 AM', '5:00 PM', 'Friday', 5, 2, '011-24363705'),
('National Philatelic Museum', 'Delhi', '10:00 AM', '5:00 PM', 'Saturday & Sunday', 5, 2, '011-23096962'),
('Partition Museum', 'Delhi', '10:00 AM', '6:00 PM', 'Monday', 10, 5, '011-23742864'),
('Kiran Nadar Museum of Art', 'Delhi', '10:30 AM', '6:30 PM', 'Monday', 100, 50, '011-43753333'),
('Jawahar Kala Kendra', 'Jaipur', '10:00 AM', '7:00 PM', 'None', 10, 5, '0141-2706721'),
('Maharaja Sawai Man Singh II Museum', 'Jaipur', '9:30 AM', '5:00 PM', 'None', 200, 100, '0141-4088888'),
('Anokhi Museum of Hand Printing', 'Jaipur', '10:30 AM', '5:00 PM', 'Sunday', 30, 15, '0141-2530226'),
('Jaipur Wax Museum', 'Jaipur', '10:00 AM', '7:00 PM', 'None', 200, 100, '0141-5182222'),
('Sardar Government Museum', 'Surat', '10:30 AM', '5:30 PM', 'Wednesday', 5, 2, '0261-2464635'),
('Baroda Museum and Picture Gallery', 'Vadodara', '10:30 AM', '5:00 PM', 'Wednesday', 10, 5, '0265-2794714'),
('Maharaja Fateh Singh Museum', 'Vadodara', '10:30 AM', '5:00 PM', 'Monday', 10, 5, '0265-2433812'),
('Lalbhai Dalpatbhai Museum', 'Ahmedabad', '10:30 AM', '5:30 PM', 'Monday', 0, 0, '079-26577331'),
('Sardar Vallabhbhai Patel National Memorial', 'Ahmedabad', '9:30 AM', '5:30 PM', 'Monday', 10, 5, '079-25506340'),
('Central Museum', 'Indore', '10:00 AM', '5:00 PM', 'Monday', 10, 5, '0731-2520067');

-- Insert shows for museums
INSERT INTO museum_shows (museum_id, show_name) VALUES
(1, 'Ancient Civilizations'), (1, 'Buddhist Art'), (1, 'Harappan Gallery'),
(2, 'Egyptian Mummy'), (2, 'Fossil Gallery'), (2, 'Art Gallery'),
(3, 'Miniature Paintings'), (3, 'Decorative Arts'), (3, 'Arms and Armour'),
(4, 'Bronze Gallery'), (4, 'Numismatics'), (4, 'Anthropology'),
(5, 'Jade Collection'), (5, 'Manuscripts'), (5, 'Clocks'),
(6, 'Planetarium Show'), (6, '3D Science Show'), (6, 'Human Biology'),
(7, 'Planetarium'), (7, 'Science Park'), (7, 'Energy Park'),
(8, 'Dinosaur Corner'), (8, 'Engine Hall'), (8, 'Electronics Gallery'),
(9, 'Fun Science Gallery'), (9, 'Transport Gallery'), (9, 'Taramandal'),
(10, 'Space Theatre'), (10, 'Dynamotion Hall'), (10, 'Evolution Park');

-- Insert facilities for museums
INSERT INTO museum_facilities (museum_id, facility_name) VALUES
(1, 'Parking'), (1, 'Cafeteria'), (1, 'Library'), (1, 'Auditorium'), (1, 'Wheelchair Access'),
(2, 'Parking'), (2, 'Library'), (2, 'Souvenir Shop'), (2, 'Wheelchair Access'),
(3, 'Parking'), (3, 'Cafeteria'), (3, 'Souvenir Shop'), (3, 'Auditorium'), (3, 'Wheelchair Access'),
(4, 'Parking'), (4, 'Library'), (4, 'Souvenir Shop'), (4, 'Wheelchair Access'),
(5, 'Parking'), (5, 'Cafeteria'), (5, 'Library'), (5, 'Souvenir Shop'), (5, 'Wheelchair Access'),
(6, 'Parking'), (6, 'Cafeteria'), (6, 'Library'), (6, 'Auditorium'), (6, 'Wheelchair Access'),
(7, 'Parking'), (7, 'Cafeteria'), (7, 'Souvenir Shop'), (7, 'Auditorium'), (7, 'Wheelchair Access'),
(8, 'Parking'), (8, 'Cafeteria'), (8, 'Library'), (8, 'Auditorium'), (8, 'Wheelchair Access'),
(9, 'Parking'), (9, 'Cafeteria'), (9, 'Library'), (9, 'Souvenir Shop'), (9, 'Wheelchair Access'),
(10, 'Parking'), (10, 'Cafeteria'), (10, 'Library'), (10, 'Auditorium'), (10, 'Wheelchair Access');

-- ============================================
-- VERIFICATION QUERIES
-- ============================================

-- Check data was loaded
SELECT 'Users loaded:' as Info, COUNT(*) as Count FROM users
UNION ALL
SELECT 'Tickets loaded:', COUNT(*) FROM tickets
UNION ALL
SELECT 'Museums loaded:', COUNT(*) FROM museums
UNION ALL
SELECT 'Museum shows loaded:', COUNT(*) FROM museum_shows
UNION ALL
SELECT 'Museum facilities loaded:', COUNT(*) FROM museum_facilities;

-- Show sample data
SELECT '=== SAMPLE TICKETS ===' as '';
SELECT id, name, price, type, available_quantity FROM tickets LIMIT 3;

SELECT '=== SAMPLE MUSEUMS ===' as '';
SELECT id, name, city, adult_price, child_price FROM museums LIMIT 5;

SELECT 'DATABASE SETUP COMPLETE!' as '';
