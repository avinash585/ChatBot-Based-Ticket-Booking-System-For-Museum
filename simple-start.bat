@echo off
echo ========================================
echo Museum Ticketing System - Simple Start
echo ========================================

echo.
echo STEP 1: Make sure MySQL is running and database is created
echo Run this in MySQL: CREATE DATABASE museum_ticketing;
echo.
pause

echo.
echo STEP 2: Starting Backend...
echo.
start "Backend" cmd /k "cd /d %~dp0backend && mvn spring-boot:run"

echo.
echo Waiting 30 seconds for backend to start...
timeout /t 30 /nobreak

echo.
echo STEP 3: Starting Frontend...
echo.
start "Frontend" cmd /k "cd /d %~dp0frontend && npm start"

echo.
echo ========================================
echo SERVERS STARTING...
echo ========================================
echo.
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
echo.
echo Wait for both to start, then test the chatbot!
echo.
pause