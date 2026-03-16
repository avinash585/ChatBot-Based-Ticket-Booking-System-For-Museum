# 🗄️ Database Setup Guide

## Multiple Ways to Setup Database

### **Option 1: Automated Setup (Recommended)**
Double-click `setup-database.bat` and follow prompts.

### **Option 2: If MySQL is not in PATH**
Double-click `setup-database-fullpath.bat`

### **Option 3: Manual Setup using MySQL Workbench**
1. Open MySQL Workbench
2. Connect to your MySQL server
3. Open `database/manual-setup.sql`
4. Execute the entire script

### **Option 4: Command Line Manual Setup**
```bash
# Connect to MySQL
mysql -u root -p

# Run the setup script
source database/manual-setup.sql
```

### **Option 5: Individual Commands**
```sql
-- Create database
CREATE DATABASE museum_ticketing;

-- Use database
USE museum_ticketing;

-- Import the init script
source database/init.sql;
```

## 🔧 Troubleshooting Database Issues

### **Error: 'mysql' is not recognized**
**Solution 1:** Add MySQL to PATH
1. Find MySQL installation (usually `C:\Program Files\MySQL\MySQL Server 8.0\bin`)
2. Add to Windows PATH environment variable
3. Restart command prompt

**Solution 2:** Use full path
```cmd
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
```

### **Error: Access denied for user 'root'**
- Make sure you're using the correct password
- Try without password: `mysql -u root`
- Check if MySQL service is running

### **Error: Can't connect to MySQL server**
1. Start MySQL service:
   - Windows: Services → MySQL80 → Start
   - Or: `net start mysql80`

### **Error: Database already exists**
This is fine! The script uses `IF NOT EXISTS` so it won't overwrite.

## ✅ Verify Database Setup

After setup, verify with these commands:
```sql
USE museum_ticketing;
SHOW TABLES;
SELECT COUNT(*) FROM tickets;
SELECT COUNT(*) FROM users;
```

You should see:
- 6 tables created
- 8 sample tickets
- 2 sample users

## 🚀 Next Steps

After database setup:
1. Start backend: `cd backend && mvn spring-boot:run`
2. Start frontend: `cd frontend && npm start`
3. Access application: http://localhost:3000

## 📝 Database Configuration

The application expects:
- **Database**: `museum_ticketing`
- **Host**: `localhost:3306`
- **Username**: `root`
- **Password**: (your MySQL root password)

To change these settings, edit:
`backend/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/museum_ticketing
    username: root
    password: your_password
```