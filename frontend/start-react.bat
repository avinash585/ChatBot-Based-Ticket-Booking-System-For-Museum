@echo off
echo Starting React Development Server...
echo.

REM Set environment variables
set BROWSER=none
set GENERATE_SOURCEMAP=false

REM Start the React app
call npx react-scripts start

pause