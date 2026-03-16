# 🚀 EXACT COMMANDS TO RUN THE APPLICATION

## ✅ **PREREQUISITES CHECK**

Run these commands to verify everything is installed:

```cmd
java -version
mvn -version
node -v
npm -v
mysql --version
```

If any command fails, install the missing software.

---

## 🗄️ **STEP 1: DATABASE SETUP**

### **Option A: Using MySQL Workbench**
1. Open MySQL Workbench
2. Connect to your MySQL server
3. Run this SQL:
```sql
CREATE DATABASE IF NOT EXISTS museum_ticketing;
USE museum_ticketing;
SOURCE C:/Users/avina/Downloads/Chatbot based Ticket Booking System/database/init.sql;
```

### **Option B: Using Command Line**
```cmd
mysql -u root -p
```
Then in MySQL prompt:
```sql
CREATE DATABASE museum_ticketing;
USE museum_ticketing;
SOURCE database/init.sql;
exit;
```

### **Option C: Using Quick Setup File**
```cmd
mysql -u root -p < quick-database-setup.sql
```

---

## 🖥️ **STEP 2: START BACKEND**

Open **Command Prompt #1** and run:

```cmd
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\backend"
mvn spring-boot:run
```

**Wait for this message:**
```
Started MuseumTicketingApplication in X.XXX seconds
```

**Test backend is working:**
Open browser: http://localhost:8080/api/tickets

---

## 🌐 **STEP 3: START FRONTEND**

Open **Command Prompt #2** (new window) and run:

```cmd
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\frontend"
npm install
npm start
```

**Wait for this message:**
```
webpack compiled successfully!
```

Browser should automatically open to: http://localhost:3000

---

## 🎯 **AUTOMATED STARTUP**

### **Option 1: Use the Automated Script**
Double-click: `RUN-APPLICATION.bat`

### **Option 2: Use PowerShell**
```powershell
# Terminal 1 - Backend
cd backend
mvn spring-boot:run

# Terminal 2 - Frontend
cd frontend
npm install
npm start
```

---

## 🧪 **TESTING THE APPLICATION**

### **1. Test Backend API**
```
http://localhost:8080/api/tickets
```
Should return JSON with 8 tickets

### **2. Test Frontend**
```
http://localhost:3000
```
Should show Museum website

### **3. Test Chatbot**
1. Click "Chatbot" in navigation
2. Type: "hello"
3. Should get welcome message
4. Type: "show tickets"
5. Should list available tickets

### **4. Test Booking**
1. Click "Booking" in navigation
2. Fill in customer details
3. Select tickets
4. Submit booking
5. Complete payment (use test card: 4111111111111111)

### **5. Test Admin Dashboard**
1. Click "Admin" in navigation
2. Should show analytics charts
3. Should display revenue and booking stats

---

## 🔧 **TROUBLESHOOTING**

### **Backend won't start:**
```cmd
# Check if port 8080 is in use
netstat -ano | findstr :8080

# If in use, kill the process
taskkill /PID <PID_NUMBER> /F

# Try starting again
cd backend
mvn clean install
mvn spring-boot:run
```

### **Frontend won't start:**
```cmd
# Clear cache and reinstall
cd frontend
rmdir /s /q node_modules
del package-lock.json
npm cache clean --force
npm install
npm start
```

### **Database connection error:**
```cmd
# Check MySQL is running
net start | findstr MySQL

# If not running, start it
net start MySQL80

# Verify database exists
mysql -u root -p -e "SHOW DATABASES;"
```

---

## 📋 **QUICK REFERENCE**

### **Start Everything:**
```cmd
RUN-APPLICATION.bat
```

### **Stop Everything:**
- Press `Ctrl+C` in both terminal windows
- Or close the terminal windows

### **Restart Backend Only:**
```cmd
cd backend
mvn spring-boot:run
```

### **Restart Frontend Only:**
```cmd
cd frontend
npm start
```

---

## 🎉 **SUCCESS INDICATORS**

✅ **Backend Running:**
- Terminal shows: "Started MuseumTicketingApplication"
- http://localhost:8080/api/tickets returns JSON

✅ **Frontend Running:**
- Terminal shows: "webpack compiled successfully"
- http://localhost:3000 shows website
- No errors in browser console (F12)

✅ **Chatbot Working:**
- Responds to "hello" with welcome message
- Shows tickets when asked
- Provides museum information

✅ **Complete System:**
- All pages load (Chatbot, Tickets, Booking, Admin)
- No error messages
- Smooth navigation between pages
- Chatbot responds intelligently

---

## 🚀 **READY TO USE!**

Your Museum Chatbot Ticketing System is now fully functional with:
- ✅ Multilingual chatbot (4 languages)
- ✅ Complete booking system
- ✅ Payment processing
- ✅ Analytics dashboard
- ✅ Responsive design
- ✅ Zero external API dependencies

**Enjoy your fully functional museum ticketing system!** 🎉