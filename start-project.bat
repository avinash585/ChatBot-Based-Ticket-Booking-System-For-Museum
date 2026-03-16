@echo off
echo ========================================
echo Museum Ticketing System Startup
echo ========================================

echo.
echo Step 1: Starting MySQL Database...
echo Make sure MySQL is running on your system
echo.

echo Step 2: Setting up Database...
echo Run this command manually if database doesn't exist:
echo mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS museum_ticketing;"
echo mysql -u root -p museum_ticketing ^< database/init.sql
echo.

echo Step 3: Starting Backend (Spring Boot)...
start "Backend Server" cmd /k "cd /d %~dp0backend && mvn spring-boot:run"

echo.
echo Waiting 30 seconds for backend to start...
timeout /t 30 /nobreak

echo.
echo Step 4: Starting Frontend (React)...
start "Frontend Server" cmd /k "cd /d %~dp0frontend && npm install && npm start"

echo.
echo ========================================
echo Both servers are starting...
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
echo ========================================
echo.
echo Press any key to exit this window...
pause