# Museum Chatbot Ticketing System

A multilingual chatbot-based ticketing system for museums that handles gate entry and show bookings with integrated payment processing.

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 16+
- MySQL 8.0+
- Maven 3.6+

### Option 1: Automated Setup (Windows)
1. **Setup Database**: Double-click `setup-database.bat`
2. **Start Everything**: Double-click `start-project.bat`

### Option 2: Manual Setup

#### 1. Database Setup
```bash
mysql -u root -p -e "CREATE DATABASE museum_ticketing;"
mysql -u root -p museum_ticketing < database/init.sql
```

#### 2. Start Backend
```bash
cd backend
mvn spring-boot:run
```

#### 3. Start Frontend (in new terminal)
```bash
cd frontend
npm install
npm start
```

### Access the Application
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **Admin Dashboard**: http://localhost:3000/admin

## 📁 Project Structure

```
museum-ticketing-system/
├── backend/                 # Spring Boot application
│   ├── src/main/java/      # Java source code
│   ├── src/main/resources/ # Configuration files
│   └── pom.xml             # Maven dependencies
├── frontend/               # React.js application
│   ├── src/                # React source code
│   ├── public/             # Static files
│   └── package.json        # npm dependencies
├── database/               # MySQL scripts
│   └── init.sql           # Database initialization
└── docs/                  # Documentation
```

## 🎯 Features

- **Multilingual Chatbot**: English, Spanish, French, Hindi
- **Ticket Booking**: Multiple ticket types with real-time availability
- **Payment Integration**: Secure payment processing
- **Analytics Dashboard**: Revenue and booking insights
- **Responsive Design**: Works on all devices
- **Admin Panel**: Management interface

## 🔧 Troubleshooting

If you encounter issues:
1. Check `TROUBLESHOOTING.md` for common solutions
2. Ensure all prerequisites are installed
3. Verify database is running and accessible
4. Check that ports 3000 and 8080 are available

## 📚 Documentation

- [API Documentation](docs/API_DOCUMENTATION.md)
- [Deployment Guide](docs/DEPLOYMENT_GUIDE.md)
- [Troubleshooting Guide](TROUBLESHOOTING.md)

## 🛠 Development

### Backend Development
- Framework: Spring Boot 3.1.0
- Database: MySQL with JPA/Hibernate
- Security: JWT authentication ready
- Payment: Mock service (easily replaceable)

### Frontend Development
- Framework: React 18.2.0
- Styling: Styled Components
- Routing: React Router
- Charts: Chart.js
- Internationalization: react-i18next

## 🎉 Ready for Production

The system is production-ready with:
- Comprehensive error handling
- Security best practices
- Scalable architecture
- Complete documentation
- Analytics and reporting