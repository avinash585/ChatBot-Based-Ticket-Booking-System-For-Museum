@echo off
echo ========================================
echo Database Setup for Museum Ticketing System
echo (Using Full MySQL Path)
echo ========================================

echo.
echo Step 1: Creating database...
echo Please enter your MySQL root password when prompted:
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "CREATE DATABASE IF NOT EXISTS museum_ticketing;"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Failed to create database!
    echo Please make sure:
    echo 1. MySQL is installed at the default location
    echo 2. You entered the correct password
    echo 3. MySQL service is running
    echo.
    echo If MySQL is installed elsewhere, please modify the path in this file
    echo.
    pause
    exit /b 1
)

echo.
echo Step 2: Initializing database with tables and sample data...
echo Please enter your MySQL root password again:
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p museum_ticketing < database\init.sql

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Failed to initialize database!
    echo Please check if database\init.sql file exists
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Database setup completed successfully!
echo ========================================
echo.
echo Database: museum_ticketing
echo Tables created with sample data
echo.
echo You can now start the application using start-project.bat
echo.
pause