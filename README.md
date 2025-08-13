# Tennis Reservation Backend

A reactive Spring WebFlux backend service for managing tennis court reservations.

## Features

- **Reactive Architecture**: Built with Spring WebFlux for high-performance, non-blocking I/O
- **JWT Authentication**: Secure token-based authentication with refresh tokens
- **Database Integration**: PostgreSQL with R2DBC for reactive database operations
- **Database Migrations**: Flyway for version-controlled database schema management
- **Court Management**: CRUD operations for tennis courts with different surface types
- **Reservation System**: Complete booking system with conflict detection
- **CORS Support**: Configured for frontend integration
- **Validation**: Comprehensive input validation using Jakarta Validation
- **Testing**: Unit and integration tests with Testcontainers

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring WebFlux** (Reactive Web)
- **Spring Security** (JWT Authentication)
- **Spring Data R2DBC** (Reactive Database Access)
- **PostgreSQL** (Primary Database)
- **Flyway** (Database Migrations)
- **Maven** (Build Tool)
- **JUnit 5** (Testing Framework)
- **Testcontainers** (Integration Testing)

## Prerequisites

- Java 17 or later
- Maven 3.6+
- PostgreSQL 12+ (or Docker for local development)

## Quick Start

### 1. Database Setup

**Option A: Using Docker (Recommended for development)**
```bash
docker run --name postgres-reservation \
  -e POSTGRES_DB=reservation_db_dev \
  -e POSTGRES_USER=reservation_user \
  -e POSTGRES_PASSWORD=reservation_pass \
  -p 5432:5432 \
  -d postgres:15
```

**Option B: Local PostgreSQL Installation**
```sql
CREATE DATABASE reservation_db_dev;
CREATE USER reservation_user WITH PASSWORD 'reservation_pass';
GRANT ALL PRIVILEGES ON DATABASE reservation_db_dev TO reservation_user;
```

### 2. Environment Configuration

Copy the application.yml and update the database configuration if needed:

```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/reservation_db_dev
    username: reservation_user
    password: reservation_pass
```

### 3. Build and Run

```bash
# Build the application
./mvnw clean compile

# Run database migrations
./mvnw flyway:migrate

# Start the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "+1234567890",
  "password": "password123",
  "confirmPassword": "password123",
  "acceptTerms": true,
  "acceptMarketing": false
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

#### Get Current User
```http
GET /api/auth/me
Authorization: Bearer <jwt-token>
```

#### Refresh Token
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "<refresh-token>"
}
```

### Court Endpoints

#### Get All Courts
```http
GET /api/courts
```

#### Get Court by ID
```http
GET /api/courts/{id}
```

#### Search Courts
```http
GET /api/courts/search?name=center&minRate=30&maxRate=50&surfaceType=HARD_COURT
```

### Reservation Endpoints (Protected)

All reservation endpoints require authentication:

```http
Authorization: Bearer <jwt-token>
```

## Database Schema

### Users Table
- User authentication and profile information
- Support for local and OAuth providers (Google)
- Email verification and marketing preferences

### Courts Table
- Tennis court information
- Surface types: CLAY, GRASS, HARD_COURT, SYNTHETIC, CARPET
- Pricing and availability management

### Reservations Table
- Booking information with time slots
- Status tracking: PENDING, CONFIRMED, CANCELLED, COMPLETED, NO_SHOW
- Conflict detection and business rules enforcement

## Configuration

### JWT Configuration
```yaml
app:
  jwt:
    secret: ${JWT_SECRET:your-secret-key}
    expiration: 86400000 # 24 hours
    refresh-expiration: 604800000 # 7 days
```

### CORS Configuration
```yaml
app:
  cors:
    allowed-origins: http://localhost:3000,http://localhost:5173
    allowed-methods: GET,POST,PUT,DELETE,OPTIONS
    allowed-headers: "*"
    allow-credentials: true
```

### Business Rules
```yaml
app:
  reservation:
    max-advance-booking-days: 30
    max-reservations-per-user: 5
    court-operating-hours:
      start: "06:00"
      end: "22:00"
    slot-duration-minutes: 60
```

## Development

### Running Tests
```bash
# Run all tests
./mvnw test

# Run only unit tests
./mvnw test -Dtest="*Test"

# Run only integration tests
./mvnw test -Dtest="*IT"
```

### Database Migrations
```bash
# Run migrations
./mvnw flyway:migrate

# Get migration info
./mvnw flyway:info

# Clean database (development only)
./mvnw flyway:clean
```

### Profiles

- **dev**: Development profile with debug logging
- **test**: Testing profile with H2 in-memory database
- **prod**: Production profile with optimized settings

## Deployment

### Docker Deployment
```bash
# Build JAR
./mvnw clean package -DskipTests

# Create Docker image
docker build -t reservation-backend .

# Run with Docker Compose
docker-compose up -d
```

### Environment Variables
- `DB_HOST`: Database host
- `DB_PORT`: Database port
- `DB_NAME`: Database name
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `JWT_SECRET`: JWT signing secret
- `GOOGLE_CLIENT_ID`: Google OAuth client ID
- `GOOGLE_CLIENT_SECRET`: Google OAuth client secret

## Monitoring

The application includes health check endpoints:

- `/api/health`: Application health status
- `/actuator/health`: Detailed health information
- `/actuator/metrics`: Application metrics
- `/actuator/info`: Application information

## Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Encryption**: BCrypt password hashing
- **CORS Protection**: Configurable cross-origin resource sharing
- **Input Validation**: Comprehensive request validation
- **SQL Injection Prevention**: Parameterized queries with R2DBC
- **Rate Limiting**: (Can be added with Spring Cloud Gateway)

## Future Enhancements

- [ ] Email verification system
- [ ] Password reset functionality
- [ ] Push notifications for reservation reminders
- [ ] Payment integration
- [ ] Admin panel for court and user management
- [ ] Booking analytics and reporting
- [ ] Multi-language support
- [ ] Mobile app API enhancements

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
