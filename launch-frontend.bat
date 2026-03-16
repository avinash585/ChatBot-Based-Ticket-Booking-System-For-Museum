@echo off
echo ========================================
echo Museum Frontend Launcher
echo ========================================

cd /d "%~dp0frontend"

echo Cleaning up...
if exist node_modules rmdir /s /q node_modules
if exist package-lock.json del package-lock.json

echo Installing dependencies...
call npm install

echo Setting environment...
set BROWSER=none
set PORT=3001
set GENERATE_SOURCEMAP=false

echo Starting React development server...
call npm start

pause