@echo off
color 0A
echo ========================================
echo MUSEUM CHATBOT TICKETING SYSTEM
echo Complete Application Startup
echo ========================================
echo.

REM Check if running as administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo WARNING: Not running as administrator
    echo Some features may not work properly
    echo.
)

echo Step 1: Checking Prerequisites...
echo ========================================
echo.

REM Check Java
echo Checking Java...
java -version >nul 2>&1
if %errorLevel% neq 0 (
    echo [ERROR] Java is not installed!
    echo Please install Java 17 from: https://adoptium.net/
    pause
    exit /b 1
) else (
    echo [OK] Java is installed
)

REM Check Maven
echo Checking Maven...
mvn -version >nul 2>&1
if %errorLevel% neq 0 (
    echo [ERROR] Maven is not installed!
    echo Please install Maven from: https://maven.apache.org/download.cgi
    pause
    exit /b 1
) else (
    echo [OK] Maven is installed
)

REM Check Node.js
echo Checking Node.js...
node -v >nul 2>&1
if %errorLevel% neq 0 (
    echo [ERROR] Node.js is not installed!
    echo Please install Node.js from: https://nodejs.org/
    pause
    exit /b 1
) else (
    echo [OK] Node.js is installed
)

REM Check MySQL
echo Checking MySQL...
mysql --version >nul 2>&1
if %errorLevel% neq 0 (
    echo [WARNING] MySQL command not found in PATH
    echo Make sure MySQL is installed and running
    echo.
) else (
    echo [OK] MySQL is installed
)

echo.
echo Step 2: Database Setup
echo ========================================
echo.
echo Please ensure MySQL is running and you have created the database.
echo Run this in MySQL if not done:
echo   CREATE DATABASE museum_ticketing;
echo   USE museum_ticketing;
echo   SOURCE database/init.sql;
echo.
set /p dbready="Have you set up the database? (Y/N): "
if /i not "%dbready%"=="Y" (
    echo.
    echo Please set up the database first, then run this script again.
    pause
    exit /b 1
)

echo.
echo Step 3: Starting Backend Server
echo ========================================
echo.
echo Starting Spring Boot application...
echo This will open in a new window.
echo Wait for "Started MuseumTicketingApplication" message.
echo.

start "Backend Server" cmd /k "cd /d %~dp0backend && echo Starting Backend... && mvn spring-boot:run"

echo Waiting 45 seconds for backend to start...
timeout /t 45 /nobreak

echo.
echo Step 4: Starting Frontend Server
echo ========================================
echo.
echo Installing frontend dependencies and starting React...
echo This will open in a new window.
echo.

start "Frontend Server" cmd /k "cd /d %~dp0frontend && echo Installing dependencies... && npm install && echo Starting Frontend... && set BROWSER=none && npm start"

echo.
echo ========================================
echo APPLICATION STARTING!
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:3000
echo.
echo Wait for both servers to start, then open:
echo http://localhost:3000
echo.
echo The browser should open automatically.
echo.
echo To stop the servers:
echo - Close the Backend Server window
echo - Close the Frontend Server window
echo.
echo ========================================
echo.

timeout /t 10

REM Open browser
start http://localhost:3000

echo Application is starting...
echo Check the server windows for any errors.
echo.
pause