# PPOB - Payment Point Online Bank

A modern Payment Point Online Bank (PPOB) application built with Spring Boot 3.5.3 and Java 21, featuring JWT authentication, Redis caching, and comprehensive API documentation.

## 🏗️ Architecture

This project implements **Clean Architecture** principles with clear separation of concerns:

```
src/main/java/com/example/ppob/
├── PpobApplication.java                # Main application entry point
├── adapter/api/                        # REST Controllers (Adapter Layer)
├── domain/                             # Domain Layer
│   ├── dto/                            # Data Transfer Objects
│   ├── repository/                     # Repository Interfaces
│   └── service/                        # Domain Service Interfaces
└── infrastructure/                     # Infrastructure Layer
    ├── config/                         # Configuration Classes
    ├── db/                             # Database Layer
    │   ├── entities/                   # JPA Entities
    │   └── repository/                 # JPA Repository implementations
    ├── exception/                      # Exception Handling
    ├── lib/constants/                  # Application Constants
    ├── redis/                          # Redis Integration
    └── security/                       # Security Components
```

## 🚀 Technologies

- **Java 21** - Modern LTS Java version
- **Spring Boot 3.5.3** - Main framework with auto-configuration
- **Spring Security 6.x** - Authentication & authorization with JWT
- **Spring Data JPA** - Database persistence with Hibernate
- **Spring Data Redis** - Redis integration for caching and sessions
- **PostgreSQL** - Primary production database
- **Redis** - Token storage and caching
- **JWT (JJWT)** - Stateless authentication tokens
- **HikariCP** - High-performance connection pooling
- **Lombok** - Reduces boilerplate code
- **Bean Validation** - Request validation with annotations
- **SpringDoc OpenAPI 3** - Interactive API documentation
- **Maven** - Dependency management and build tool

## 📋 Prerequisites

- **Java 21** or higher
- **PostgreSQL 12+** (for production)
- **Redis 6+** (for token management and caching)
- **Maven 3.9+** (or use the included wrapper)

## 🛠️ Installation & Setup

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd ppob
```

### 2. Database Setup

#### PostgreSQL Configuration

```sql
-- Create database and user
CREATE DATABASE ppob;
CREATE USER postgres WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE ppob TO postgres;

-- Connect to the database
\c ppob;

-- Grant schema permissions
GRANT ALL ON SCHEMA public TO postgres;
```

### 3. Redis Setup

#### Using Docker (Recommended):

```bash
# Run Redis container
docker run -d --name ppob-redis -p 6379:6379 redis:7-alpine

# Verify Redis is running
redis-cli ping
```

#### Using Local Installation:

```bash
# macOS with Homebrew
brew install redis
brew services start redis

# Ubuntu/Debian
sudo apt-get install redis-server
sudo systemctl start redis-server

# Verify installation
redis-cli ping  # Should return: PONG
```

### 4. Environment Configuration

Create or update `src/main/resources/application.yml`:

```yaml
spring:
  profiles:
    active: dev

  application:
    name: PPOB

  # Database Configuration
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver

    # HikariCP Connection Pool
    hikari:
      connection-timeout: 20000
      maximum-pool-size: 10
      minimum-idle: 5
      idle-timeout: 300000
      max-lifetime: 1200000
      leak-detection-threshold: 60000
      pool-name: HikariCP-PPOB
      auto-commit: true

  # JPA Configuration
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: update # Use 'validate' in production
      default_schema: ppob
      jdbc:
        time_zone: UTC
      format_sql: true
      use_sql_comments: true
      type:
        preferred_uuid_jdbc_type: CHAR
    show-sql: true

  # Redis Configuration
  data:
    redis:
      host: localhost
      port: 6379
      password: # Leave empty if no password
      database: 0
      timeout: 2000ms
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: -1ms

  # Jackson JSON Configuration
  jackson:
    time-zone: UTC
    date-format: yyyy-MM-dd'T'HH:mm:ss.SSSXXX
    serialization:
      write-dates-as-timestamps: false

# Server Configuration
server:
  port: 8080
  servlet:
    context-path: /
  error:
    include-message: always
    include-binding-errors: always

# JWT Configuration
jwt:
  secret: "my-super-secret-key-my-super-secret-key-123456" # Change in production!
  access-token-expiration: 3600000 # 1 hour in milliseconds
  refresh-token-expiration: 604800000 # 7 days in milliseconds

# API Documentation
springdoc:
  api-docs:
    enabled: true
    path: /v3/api-docs
  swagger-ui:
    enabled: true
    path: /swagger-ui.html
    try-it-out-enabled: true
    operations-sorter: method
    tags-sorter: alpha
    disable-swagger-default-url: true

# Actuator/Management Endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,datasource
  endpoint:
    health:
      show-details: always

# Logging Configuration
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
    com.example.ppob: DEBUG
    com.zaxxer.hikari: DEBUG
    org.springframework.jdbc: DEBUG
    org.springframework.security: INFO
    org.springframework.data.redis: INFO
    root: INFO
```

### 5. Build and Run

```bash
# Install dependencies and compile
./mvnw clean compile

# Run tests to ensure everything works
./mvnw test

# Start the application
./mvnw spring-boot:run

# Alternative: Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The application will start on **http://localhost:8080**

### 6. Verify Installation

After startup, verify the application is working:

```bash
# Health check
curl http://localhost:8080/api/health

# Swagger UI (in browser)
open http://localhost:8080/swagger-ui.html

# Test Redis connection
curl -X POST "http://localhost:8080/api/test/redis/string?key=test&value=hello"
curl "http://localhost:8080/api/test/redis/string?key=test"
```

#### Using Local Installation:

```bash
# macOS
brew install redis
brew services start redis

# Ubuntu/Debian
sudo apt-get install redis-server
sudo systemctl start redis-server
```

### 4. Configure Application

Update `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: PPOB

  profiles:
    active: dev # dev, prod

  # Database Configuration
  datasource:
    # Development (H2)
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: password

    # Production (PostgreSQL) - uncomment for production
    # url: jdbc:postgresql://localhost:5432/ppob_db
    # username: ppob_user
    # password: ppob_password
    # driver-class-name: org.postgresql.Driver

    # Connection Pool
    hikari:
      connection-timeout: 20000
      maximum-pool-size: 10
      minimum-idle: 5

  # JPA Configuration
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect # Use PostgreSQLDialect for production
    hibernate:
      ddl-auto: create-drop # Use 'update' for production
    show-sql: true

  # H2 Console (Development only)
  h2:
    console:
      enabled: true
      path: /h2-console

  # Redis Configuration
  data:
    redis:
      repositories:
        enabled: true # Set to false if Redis is not available
      host: localhost
      port: 6379
      timeout: 2000ms

  # Validation
  validation:
    enabled: true

# JWT Configuration
jwt:
  secret: mySecretKey1234567890123456789012345678901234567890 # Change in production
  access-token-expiration: 3600000 # 1 hour
  refresh-token-expiration: 604800000 # 7 days

# Management Endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always

# Logging
logging:
  level:
    com.example.ppob: DEBUG
    org.springframework.security: INFO
```

### 5. Build and Run

```bash
# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Start the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## 🎯 Implemented Features

### ✅ Authentication & Authorization

- **JWT-based authentication** with access and refresh tokens
- **User registration** with validation
- **Secure login/logout** with token blacklisting
- **Password encryption** using BCrypt
- **Token refresh** mechanism
- **Protected endpoints** with Spring Security

### ✅ User Management

- **User registration** with comprehensive validation
- **User profile** retrieval
- **Duplicate prevention** (username, email, phone)
- **Clean Architecture** implementation

### ✅ Health Monitoring

- **Comprehensive health checks** for database, Redis, and memory
- **Database connection monitoring** with pool metrics
- **Redis connectivity** testing
- **Memory usage** tracking with thresholds
- **Application information** display

### ✅ API Features

- **Standardized responses** with BaseResponse wrapper
- **Global exception handling** with user-friendly messages
- **Input validation** with detailed error messages
- **OpenAPI documentation** with Swagger UI
- **CORS support** for frontend integration

### ✅ Development Features

- **Environment-based configuration** (dev/prod)
- **Comprehensive logging** with structured output
- **Error tracking** with development/production modes
- **Database migrations** support

## 📋 API Endpoints

### Authentication Endpoints

```http
POST   /api/auth/register     # User registration
POST   /api/auth/login        # User login
POST   /api/auth/refresh      # Refresh access token
POST   /api/auth/logout       # Logout (requires auth)
GET    /api/auth/me          # Get current user (requires auth)
GET    /api/auth/validate    # Validate token (requires auth)
```

### User Management

```http
POST   /api/users            # Create user (alternative to register)
GET    /api/users/{id}       # Get user by ID (requires auth)
GET    /api/users/username/{username} # Get user by username (requires auth)
```

### Health Monitoring

```http
GET    /api/health           # Comprehensive health check
GET    /api/health/database  # Database health only
GET    /api/health/redis     # Redis health only
GET    /api/health/memory    # Memory health only
GET    /api/ping            # Simple ping endpoint
```

### Development Endpoints

```http
GET    /h2-console          # H2 database console (dev only)
GET    /swagger-ui.html     # API documentation
GET    /actuator/health     # Spring Boot health endpoint
```

## 🧪 Testing

### API Testing Examples

#### 1. Register a new user

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "SecurePass123!",
    "email": "john@example.com",
    "phoneNumber": "+1234567890",
    "fullName": "John Doe"
  }'
```

#### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "SecurePass123!"
  }'
```

#### 3. Access protected endpoint

```bash
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8080/api/auth/me
```

#### 4. Health check

```bash
curl http://localhost:8080/api/health | jq
```

### Unit Tests

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=UserServiceTest

# Run tests with coverage
./mvnw test jacoco:report
```

## 📊 API Documentation

API documentation is available at:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`

The documentation includes:

- Authentication flows
- Request/response schemas
- Error codes and messages
- Interactive API testing

## 🔒 Security Features

- **JWT Authentication** with configurable expiration
- **Password Encryption** using BCrypt
- **Token Blacklisting** on logout
- **CORS Configuration** for secure cross-origin requests
- **Input Validation** to prevent malicious data
- **SQL Injection Protection** through JPA
- **Error Message Sanitization** in production

## 📈 Monitoring & Health

The application provides comprehensive monitoring:

### Health Check Response Example:

```json
{
  "code": "SUCCESS",
  "message": "Health check successful",
  "data": {
    "status": "UP",
    "responseTimeMs": 25,
    "database": {
      "status": "UP",
      "type": "PostgreSQL",
      "responseTimeMs": 15,
      "connectionPool": {
        "activeConnections": 1,
        "totalConnections": 5,
        "maxPoolSize": 10
      }
    },
    "redis": {
      "status": "UP",
      "responseTimeMs": 5
    },
    "memory": {
      "status": "UP",
      "usagePercentage": 45.2,
      "maxMemoryMb": 2048,
      "usedMemoryMb": 924
    }
  }
}
```

## 🐳 Docker Support

### Dockerfile

```dockerfile
FROM openjdk:21-jdk-slim

WORKDIR /app
COPY target/ppob-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Docker Compose

```yaml
version: "3.8"
services:
  ppob-app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/ppob_db
      - SPRING_REDIS_HOST=redis
    depends_on:
      - postgres
      - redis

  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: ppob_db
      POSTGRES_USER: ppob_user
      POSTGRES_PASSWORD: ppob_password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

volumes:
  postgres_data:
  redis_data:
```

### Running with Docker

```bash
# Build and run
docker-compose up --build

# Run in background
docker-compose up -d

# View logs
docker-compose logs -f ppob-app
```

## 🚀 Future Features (Planned)

- [ ] **Bill Payment Services**

  - Electricity bill payment
  - Water bill payment
  - Telecommunication services

- [ ] **Top-up Services**

  - Mobile phone credit
  - E-wallet top-up
  - Gaming vouchers

- [ ] **Financial Features**

  - Transaction history
  - Payment reports
  - Account balance management

- [ ] **Advanced Security**

  - Rate limiting
  - 2FA authentication
  - Audit logging

- [ ] **Performance Features**
  - Redis caching
  - Database optimization
  - CDN integration

## 🏃‍♂️ Development

### Code Style Guidelines

- Follow Java naming conventions
- Use Lombok annotations to reduce boilerplate
- Write unit tests for all business logic
- Follow Clean Architecture principles
- Use meaningful commit messages

### Adding New Features

1. **Domain First**: Start with domain models in `domain/model/`
2. **Define Contracts**: Create repository interfaces in `domain/repository/`
3. **Application Logic**: Implement services in `application/service/`
4. **DTOs**: Create request/response DTOs in `application/dto/`
5. **Controllers**: Add REST endpoints in `adapter/api/`
6. **Infrastructure**: Implement repositories in `infrastructure/persistence/`
7. **Tests**: Write comprehensive tests

### Environment Variables

For production deployment:

```bash
export SPRING_PROFILES_ACTIVE=prod
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ppob_db
export SPRING_DATASOURCE_USERNAME=ppob_user
export SPRING_DATASOURCE_PASSWORD=secure_password
export JWT_SECRET=your_secure_jwt_secret_key_here
export SPRING_REDIS_HOST=localhost
export SPRING_REDIS_PORT=6379
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/payment-system`)
3. Follow the coding standards
4. Write tests for new functionality
5. Commit your changes (`git commit -m 'Add payment system feature'`)
6. Push to the branch (`git push origin feature/payment-system`)
7. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:

- Create an issue in the repository
- Check the API documentation at `/swagger-ui.html`
- Review the health endpoints for system status

## 🗂️ Project Status

**Current Version**: 1.0.0 (Active Development)

### Completed ✅

- Clean Architecture implementation
- JWT Authentication system
- User management with validation
- Comprehensive health monitoring
- API documentation with Swagger
- Global exception handling
- Database integration (PostgreSQL/H2)
- Redis integration for caching
- Docker support
- Security configuration

### In Progress 🚧

- Payment gateway integration
- Bill payment services
- Transaction management
- Admin dashboard

### Planned 📋

- Mobile app API
- Real-time notifications
- Analytics and reporting
- Multi-tenant support

---

**Built with ❤️ using Clean Architecture and modern Java practices**

**Happy Coding! 🚀**
