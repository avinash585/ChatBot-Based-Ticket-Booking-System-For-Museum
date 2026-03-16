-- CLEANUP DUPLICATE TICKETS
-- Run this in MySQL Workbench to remove duplicate tickets

USE museum_ticketing;

-- Step 1: Delete all booking-related data (to avoid foreign key constraints)
DELETE FROM booking_items;
DELETE FROM bookings;

-- Step 2: Delete all tickets
DELETE FROM tickets;

-- Step 3: Reset auto-increment counter
ALTER TABLE tickets AUTO_INCREMENT = 1;

-- Step 4: Insert clean ticket data (ONLY 8 tickets)
INSERT INTO tickets (name, description, price, type, available_quantity, max_quantity_per_booking, active) VALUES
('General Admission', 'Access to all permanent exhibitions and galleries', 15.00, 'GENERAL_ENTRY', 500, 10, true),
('Special Exhibition: Space Exploration', 'Exclusive access to our space exploration exhibition', 25.00, 'SPECIAL_EXHIBITION', 200, 8, true),
('Guided Tour', 'Professional guided tour of the museum highlights', 35.00, 'GUIDED_TOUR', 50, 6, true),
('Science Workshop for Kids', 'Interactive science workshop for children aged 6-12', 20.00, 'WORKSHOP', 30, 4, true),
('Evening Lecture Series', 'Monthly evening lectures by renowned scientists', 12.00, 'EVENT', 100, 5, true),
('Family Package', 'Admission for 2 adults and 2 children', 45.00, 'GENERAL_ENTRY', 100, 2, true),
('Student Discount', 'Discounted admission for students with valid ID', 10.00, 'GENERAL_ENTRY', 200, 8, true),
('Senior Citizen', 'Discounted admission for visitors 65+', 12.00, 'GENERAL_ENTRY', 150, 6, true);

-- Step 5: Verify the cleanup
SELECT '=== VERIFICATION ===' as '';
SELECT COUNT(*) as 'Total Tickets (Should be 8)' FROM tickets;

SELECT '=== TICKET LIST ===' as '';
SELECT id, name, price, type, available_quantity FROM tickets ORDER BY id;

SELECT 'CLEANUP COMPLETE! Now refresh your browser at http://localhost:3002/tickets' as 'Status';
