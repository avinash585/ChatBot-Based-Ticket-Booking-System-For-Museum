# Installation Requirements - Missing Software

## Current Status

✅ **Node.js** - Installed (v24.13.0)
✅ **npm** - Installed (v11.6.2)
❌ **Java** - NOT INSTALLED
❌ **MySQL** - NOT INSTALLED

## Required Software Installation

### 1. Install Java 17 or Higher

#### Option A: Download from Oracle
1. Visit: https://www.oracle.com/java/technologies/downloads/
2. Download: Java 17 or Java 21 (Windows x64 Installer)
3. Run the installer
4. Follow installation wizard
5. Verify: Open new terminal and run `java -version`

#### Option B: Download OpenJDK
1. Visit: https://adoptium.net/
2. Download: Temurin 17 or 21 (Windows x64 .msi)
3. Run the installer
4. Check "Set JAVA_HOME variable" during installation
5. Check "Add to PATH" during installation
6. Verify: Open new terminal and run `java -version`

### 2. Install MySQL 8.0 or Higher

#### Option A: MySQL Installer (Recommended)
1. Visit: https://dev.mysql.com/downloads/installer/
2. Download: mysql-installer-community (Windows)
3. Run the installer
4. Choose "Developer Default" or "Server only"
5. Set root password (remember this!)
6. Complete installation
7. Verify: Open new terminal and run `mysql --version`

#### Option B: MySQL Workbench (GUI + Server)
1. Visit: https://dev.mysql.com/downloads/workbench/
2. Download MySQL Workbench (includes server)
3. Install and configure
4. Set root password

### 3. Install Maven (Optional - included in project)

Maven is included in the project via Maven Wrapper (mvnw), but you can install it globally:

1. Visit: https://maven.apache.org/download.cgi
2. Download: Binary zip archive
3. Extract to C:\Program Files\Maven
4. Add to PATH: C:\Program Files\Maven\bin
5. Verify: `mvn -version`

## After Installation

### Step 1: Verify All Tools
Open a NEW terminal (important!) and run:
```cmd
java -version
mysql --version
node -v
npm -v
```

All should show version numbers.

### Step 2: Setup Database
```cmd
setup-complete-database.bat
```

Enter MySQL credentials when prompted.

### Step 3: Start Backend
```cmd
start-backend.bat
```

Wait for "Started MuseumTicketingApplication"

### Step 4: Start Frontend
```cmd
cd frontend
npm install
npm start
```

Browser opens at http://localhost:3000

## Quick Installation Links

### Java
- Oracle JDK: https://www.oracle.com/java/technologies/downloads/#java17
- OpenJDK (Adoptium): https://adoptium.net/temurin/releases/?version=17

### MySQL
- MySQL Community Server: https://dev.mysql.com/downloads/mysql/
- MySQL Installer: https://dev.mysql.com/downloads/installer/

### Maven (Optional)
- Apache Maven: https://maven.apache.org/download.cgi

## Troubleshooting

### "Command not recognized" errors
- Close and reopen terminal after installation
- Check Windows Environment Variables (PATH)
- Restart computer if needed

### MySQL Connection Issues
- Ensure MySQL service is running (Services.msc)
- Check credentials in backend/src/main/resources/application.yml
- Default: username=root, password=(your password)

### Java Version Issues
- Need Java 17 or higher
- Check JAVA_HOME environment variable
- Ensure correct version in PATH

## Alternative: Docker Setup (Advanced)

If you prefer Docker:

1. Install Docker Desktop
2. Create docker-compose.yml (provided separately)
3. Run: `docker-compose up`

This will set up MySQL, Backend, and Frontend in containers.

## Estimated Installation Time

- Java: 5-10 minutes
- MySQL: 10-15 minutes
- Database Setup: 2 minutes
- Total: ~20-30 minutes

## Need Help?

Check these files:
- TROUBLESHOOTING.md
- QUICK_START_GUIDE.md
- DATABASE_SETUP_GUIDE.md
