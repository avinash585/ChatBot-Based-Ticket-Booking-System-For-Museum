# Museum Frontend Starter - PowerShell Version
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Museum Frontend Starter" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set environment variables
$env:COMSPEC = "C:\Windows\System32\cmd.exe"
$env:PATH = "$env:PATH;C:\Windows\System32"
$env:BROWSER = "none"
$env:GENERATE_SOURCEMAP = "false"

# Navigate to frontend directory
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location "$scriptPath\frontend"

Write-Host "Current directory: $(Get-Location)" -ForegroundColor Yellow
Write-Host ""

# Check if node_modules exists
if (-not (Test-Path "node_modules")) {
    Write-Host "Installing dependencies..." -ForegroundColor Yellow
    npm install
}

Write-Host ""
Write-Host "Starting React development server..." -ForegroundColor Green
Write-Host "This will open your browser to http://localhost:3000" -ForegroundColor Green
Write-Host ""

# Start the React app
npm start

Read-Host "Press Enter to exit"