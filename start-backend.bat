@echo off
echo Starting Museum Ticketing System Backend...
cd /d %~dp0
echo Current directory: %CD%
echo Building and starting Spring Boot application...
call mvn clean install
if %ERRORLEVEL% NEQ 0 (
    echo Build failed! Check the error messages above.
    pause
    exit /b 1
)
echo Starting application...
call mvn spring-boot:run
pause