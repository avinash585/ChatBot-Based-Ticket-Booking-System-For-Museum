# 🔧 Troubleshooting Guide

## Frontend Not Loading / Chatbot UI Not Displaying

### **Step 1: Check Prerequisites**
```bash
# Check Node.js version (should be 16+)
node --version

# Check npm version
npm --version
```

### **Step 2: Clean Installation**
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm start
```

### **Step 3: Check Console Errors**
1. Open browser Developer Tools (F12)
2. Check Console tab for JavaScript errors
3. Check Network tab for failed API calls

### **Step 4: Verify Backend is Running**
```bash
# Test backend API directly
curl http://localhost:8080/api/tickets
```

### **Step 5: Database Connection Issues**
```bash
# Check MySQL is running
mysql -u root -p
USE museum_ticketing;
SHOW TABLES;
```

## Common Issues & Solutions

### **Issue 1: "Cannot resolve dependency" errors**
**Solution:**
```bash
cd frontend
npm install --legacy-peer-deps
```

### **Issue 2: CORS errors in browser console**
**Solution:** Backend WebConfig.java is already configured. If still having issues:
```bash
# Add to application.yml
spring:
  web:
    cors:
      allowed-origins: "http://localhost:3000"
```

### **Issue 3: Port already in use**
**Frontend (3000):**
```bash
# Kill process on port 3000
npx kill-port 3000
npm start
```

**Backend (8080):**
```bash
# Kill process on port 8080
netstat -ano | findstr :8080
taskkill /PID <PID_NUMBER> /F
```

### **Issue 4: Database connection failed**
**Solution:**
1. Start MySQL service
2. Create database: `CREATE DATABASE museum_ticketing;`
3. Run init script: `mysql -u root -p museum_ticketing < database/init.sql`
4. Update credentials in `backend/src/main/resources/application.yml`

### **Issue 5: Blank page or React errors**
**Solution:**
```bash
cd frontend
npm install react@18.2.0 react-dom@18.2.0
npm start
```

## Quick Start Commands

### **Option 1: Manual Start**
```bash
# Terminal 1 - Backend
cd backend
mvn spring-boot:run

# Terminal 2 - Frontend  
cd frontend
npm install
npm start
```

### **Option 2: Using Batch Files (Windows)**
```bash
# Double-click start-backend.bat
# Double-click start-frontend.bat
```

## Verification Steps

### **1. Backend Health Check**
Visit: http://localhost:8080/api/tickets
Should return JSON array of tickets

### **2. Frontend Loading**
Visit: http://localhost:3000
Should show Museum header and chatbot interface

### **3. Chatbot Test**
1. Type "hello" in chatbot
2. Should get welcome response
3. Type "show tickets" 
4. Should display available tickets

## Still Having Issues?

### **Check These Files Exist:**
- `frontend/src/index.js`
- `frontend/src/App.js`
- `frontend/src/components/ChatbotInterface.js`
- `frontend/public/index.html`
- `backend/src/main/java/com/museum/ticketing/MuseumTicketingApplication.java`

### **Verify Dependencies:**
```bash
cd frontend
npm list react react-dom react-router-dom axios styled-components
```

### **Reset Everything:**
```bash
# Backend
cd backend
mvn clean
mvn install

# Frontend
cd frontend
rm -rf node_modules package-lock.json
npm install
npm start
```

## Contact Support
If issues persist, check:
1. All files are in correct directories
2. No syntax errors in code files
3. Database is properly initialized
4. Ports 3000 and 8080 are available