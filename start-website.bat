@echo off
echo ========================================
echo Museum Ticketing System - Website Startup
echo ========================================

echo.
echo IMPORTANT: Make sure you have completed database setup first!
echo If not, run setup-database.bat before continuing.
echo.

set /p continue="Press Enter to continue or Ctrl+C to exit..."

echo.
echo Step 1: Starting Backend Server...
echo.
start "Backend Server" cmd /k "cd /d %~dp0backend && echo Starting Spring Boot... && mvn spring-boot:run"

echo Waiting 30 seconds for backend to start...
timeout /t 30 /nobreak

echo.
echo Step 2: Starting Frontend Server...
echo.
start "Frontend Server" cmd /k "cd /d %~dp0frontend && echo Installing dependencies... && npm install && echo Starting React... && npm start"

echo.
echo ========================================
echo SERVERS STARTING...
echo ========================================
echo.
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
echo.
echo Wait for both servers to start, then open:
echo http://localhost:3000
echo.
echo The website should open automatically in your browser.
echo.
pause