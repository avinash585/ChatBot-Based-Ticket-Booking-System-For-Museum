@echo off
echo ========================================
echo Museum Ticketing System - DEMO MODE
echo Frontend Only (Backend Required for Full Functionality)
echo ========================================
echo.
echo NOTE: This will start the frontend interface.
echo For full functionality, you need to:
echo   1. Install Java 17+
echo   2. Install MySQL 8.0+
echo   3. Run setup-complete-database.bat
echo   4. Run start-backend.bat
echo.
echo See INSTALLATION_REQUIREMENTS.md for details.
echo.
echo Starting frontend in 3 seconds...
timeout /t 3 /nobreak >nul
echo.

cd frontend
echo Installing/updating dependencies...
call npm install

echo.
echo Starting React development server...
echo Browser will open at http://localhost:3000
echo.
echo NOTE: Chatbot will not work without backend!
echo.

start cmd /k "npm start"

echo.
echo Frontend starting in new window...
echo Close this window when done.
pause
