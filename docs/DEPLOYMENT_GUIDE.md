# Deployment Guide

## Prerequisites

- Java 17 or higher
- Node.js 16 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

## Local Development Setup

### 1. Database Setup

1. Install MySQL and create a database:
```sql
CREATE DATABASE museum_ticketing;
```

2. Update database credentials in `backend/src/main/resources/application.yml`

3. Run the initialization script:
```bash
mysql -u root -p museum_ticketing < database/init.sql
```

### 2. Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Install dependencies and run:
```bash
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The frontend will start on `http://localhost:3000`

## Production Deployment

### Docker Deployment

1. Create a `docker-compose.yml` file:

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: museum_ticketing
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./database/init.sql:/docker-entrypoint-initdb.d/init.sql

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/museum_ticketing
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: rootpassword

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
```

2. Create Dockerfiles:

**Backend Dockerfile:**
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

**Frontend Dockerfile:**
```dockerfile
FROM node:16-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

3. Deploy:
```bash
docker-compose up -d
```

### Cloud Deployment (AWS)

#### Using AWS Elastic Beanstalk

1. **Backend Deployment:**
   - Package the Spring Boot application: `mvn clean package`
   - Create an Elastic Beanstalk application
   - Upload the JAR file
   - Configure environment variables for database connection

2. **Frontend Deployment:**
   - Build the React app: `npm run build`
   - Deploy to S3 with CloudFront for CDN

3. **Database:**
   - Use AWS RDS for MySQL
   - Update connection strings in application properties

#### Using Kubernetes

1. Create Kubernetes manifests:

**mysql-deployment.yaml:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: mysql
spec:
  replicas: 1
  selector:
    matchLabels:
      app: mysql
  template:
    metadata:
      labels:
        app: mysql
    spec:
      containers:
      - name: mysql
        image: mysql:8.0
        env:
        - name: MYSQL_ROOT_PASSWORD
          value: "rootpassword"
        - name: MYSQL_DATABASE
          value: "museum_ticketing"
        ports:
        - containerPort: 3306
```

**backend-deployment.yaml:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: backend
spec:
  replicas: 2
  selector:
    matchLabels:
      app: backend
  template:
    metadata:
      labels:
        app: backend
    spec:
      containers:
      - name: backend
        image: museum-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: "jdbc:mysql://mysql:3306/museum_ticketing"
```

2. Apply manifests:
```bash
kubectl apply -f mysql-deployment.yaml
kubectl apply -f backend-deployment.yaml
kubectl apply -f frontend-deployment.yaml
```

## Environment Configuration

### Backend Environment Variables

- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `SPRING_SECURITY_JWT_SECRET` - JWT secret key
- `PAYMENT_GATEWAY_API_KEY` - Payment gateway API key
- `PAYMENT_GATEWAY_SECRET_KEY` - Payment gateway secret key

### Frontend Environment Variables

Create a `.env` file in the frontend directory:

```
REACT_APP_API_BASE_URL=http://localhost:8080/api
REACT_APP_WEBSOCKET_URL=ws://localhost:8080/ws
```

## SSL/HTTPS Configuration

For production, configure SSL certificates:

1. **Using Let's Encrypt with Nginx:**
```bash
sudo certbot --nginx -d yourdomain.com
```

2. **Update Nginx configuration:**
```nginx
server {
    listen 443 ssl;
    server_name yourdomain.com;
    
    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;
    
    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## Monitoring and Logging

1. **Application Monitoring:**
   - Use Spring Boot Actuator for health checks
   - Integrate with Prometheus and Grafana

2. **Log Management:**
   - Configure centralized logging with ELK stack
   - Set up log rotation and retention policies

3. **Database Monitoring:**
   - Monitor MySQL performance
   - Set up automated backups

## Security Considerations

1. **API Security:**
   - Implement rate limiting
   - Use HTTPS in production
   - Validate all input data
   - Implement proper authentication and authorization

2. **Database Security:**
   - Use strong passwords
   - Limit database access
   - Regular security updates

3. **Payment Security:**
   - Use PCI DSS compliant payment processors
   - Never store sensitive payment data
   - Implement proper encryption

## Backup and Recovery

1. **Database Backups:**
```bash
# Daily backup script
mysqldump -u root -p museum_ticketing > backup_$(date +%Y%m%d).sql
```

2. **Application Backups:**
   - Regular code repository backups
   - Configuration file backups
   - Static asset backups

## Performance Optimization

1. **Backend Optimization:**
   - Enable database connection pooling
   - Implement caching with Redis
   - Optimize database queries

2. **Frontend Optimization:**
   - Enable gzip compression
   - Use CDN for static assets
   - Implement lazy loading

3. **Database Optimization:**
   - Add proper indexes
   - Regular query optimization
   - Monitor slow queries