@echo off
echo ========================================
echo Starting Museum Ticketing Frontend
echo ========================================

echo.
echo Navigating to frontend directory...
cd /d "%~dp0frontend"

echo Current directory: %CD%
echo.

echo Checking if node_modules exists...
if not exist "node_modules" (
    echo node_modules not found. Installing dependencies...
    call npm install
    if %ERRORLEVEL% NEQ 0 (
        echo.
        echo ERROR: npm install failed!
        echo Please make sure Node.js is installed and try again.
        echo.
        pause
        exit /b 1
    )
) else (
    echo node_modules found. Skipping installation.
)

echo.
echo Starting React development server...
echo This will open your browser automatically to http://localhost:3000
echo.

call npm start

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Failed to start React development server!
    echo Please check the error messages above.
    echo.
    pause
    exit /b 1
)

pause