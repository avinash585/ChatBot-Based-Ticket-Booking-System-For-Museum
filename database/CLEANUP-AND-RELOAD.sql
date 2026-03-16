-- CLEANUP AND RELOAD DATABASE
-- Run this if you have duplicate data

USE museum_ticketing;

-- Delete all data (keeps table structure)
DELETE FROM chat_messages;
DELETE FROM chat_conversations;
DELETE FROM booking_items;
DELETE FROM bookings;
DELETE FROM museum_facilities;
DELETE FROM museum_shows;
DELETE FROM museums;
DELETE FROM tickets;
DELETE FROM users;

-- Reset auto-increment counters
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE tickets AUTO_INCREMENT = 1;
ALTER TABLE museums AUTO_INCREMENT = 1;
ALTER TABLE bookings AUTO_INCREMENT = 1;
ALTER TABLE booking_items AUTO_INCREMENT = 1;
ALTER TABLE chat_conversations AUTO_INCREMENT = 1;
ALTER TABLE chat_messages AUTO_INCREMENT = 1;

-- Now run the complete-setup.sql file to reload fresh data
SELECT 'Database cleaned! Now run complete-setup.sql to reload data.' as Message;
