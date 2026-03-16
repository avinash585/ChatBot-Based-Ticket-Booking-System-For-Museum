@echo off
echo ========================================
echo Museum Frontend Starter (PATH FIX)
echo ========================================

REM Set the correct COMSPEC
set COMSPEC=C:\Windows\System32\cmd.exe

REM Add System32 to PATH for this session
set PATH=%PATH%;C:\Windows\System32

REM Navigate to frontend directory
cd /d "%~dp0frontend"

echo Current directory: %CD%
echo.

REM Check if node_modules exists
if not exist "node_modules" (
    echo Installing dependencies...
    call npm install
)

echo.
echo Starting React development server...
echo This will open your browser to http://localhost:3000
echo.

REM Set environment variables for React
set BROWSER=none
set GENERATE_SOURCEMAP=false

REM Start the React app
call npm start

pause