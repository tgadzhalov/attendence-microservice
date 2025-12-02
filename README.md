# Attendance Microservice

A Spring Boot microservice for managing student attendance records. This service provides REST API endpoints for marking attendance (Absent/Late) and retrieving attendance history.

## 🚀 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+** (or compatible database)
- **Git**

## 📋 Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/tgadzhalov/attendence-microservice.git
cd attendence-microservice
```

### 2. Database Configuration

1. **Install and start MySQL** on your machine

2. **Create the database** (or it will be created automatically):
   ```sql
   CREATE DATABASE IF NOT EXISTS attendance_microservice;
   ```

3. **Configure database credentials** in `src/main/resources/application.properties`:
   
   **Option 1: Set environment variables (recommended)**
   ```bash
   export DB_USERNAME=your_username
   export DB_PASSWORD=your_password
   ```
   
   **Option 2: Update application.properties directly**
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/attendance_microservice?createDatabaseIfNotExist=true
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```
   
   **Note**: The application uses environment variables by default. If not set, it will use `root` for username and empty password. Make sure to configure these before running.

### 3. JWT Configuration

**CRITICAL**: The JWT secret **MUST match** the secret used in the main OnlineNotebook application.

Update `src/main/resources/application.properties`:
```properties
jwt.secret=your-shared-secret-key-between-monolith-and-microservice-must-be-at-least-256-bits-long-for-HS256-algorithm
```

**⚠️ Security Note**: 
- This secret must be **identical** to the one in the main application
- For production, use a strong, randomly generated secret key
- Store it securely (environment variables, secrets manager, etc.)
- The secret must be at least 256 bits long for HS256 algorithm

### 4. Build the Project

```bash
mvn clean install
```

Or using the Maven wrapper:
```bash
./mvnw clean install
```

On Windows:
```bash
mvnw.cmd clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Or using the Maven wrapper:
```bash
./mvnw spring-boot:run
```

On Windows:
```bash
mvnw.cmd spring-boot:run
```

The microservice will start on **http://localhost:8081**

## 🔧 Configuration

### Application Properties

Key configuration in `src/main/resources/application.properties`:

- **Port**: 8081 (default)
- **Database**: MySQL connection settings
- **JWT**: Secret key (must match main application)
- **JPA**: Hibernate settings (DDL auto-update enabled)

### Port

Default port: **8081**

To change the port, add to `application.properties`:
```properties
server.port=8081
```

## 🔐 Security

This microservice is **secured with JWT authentication**. 

- All endpoints require a valid JWT token in the `Authorization` header
- The token must be signed with the same secret as configured in the main application
- The main application (OnlineNotebook) automatically includes the JWT token when making requests

**Direct browser access** to endpoints will return `403 Forbidden` - this is expected behavior.

## 📡 API Endpoints

### Base URL
```
http://localhost:8081/api/v1/attendance
```

### Endpoints

#### Create Attendance Record
```http
POST /api/v1/attendance
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "studentId": "uuid",
  "studentName": "John Doe",
  "studentClass": "10A",
  "status": "ABSENT" | "LATE",
  "markedById": "uuid"
}
```

#### Get Attendance by Student
```http
GET /api/v1/attendance/student/{studentId}
Authorization: Bearer <jwt-token>
```

#### Get Attendance by ID
```http
GET /api/v1/attendance/{id}
Authorization: Bearer <jwt-token>
```

#### Delete Attendance
```http
DELETE /api/v1/attendance/{id}
Authorization: Bearer <jwt-token>
```

## 🏃 Running with the Main Application

**Important**: This microservice must be started **before** the main OnlineNotebook application.

1. **Start this microservice first** (port 8081)
2. **Then start the main application** (port 8080)
3. Ensure both use the **same JWT secret**

## 🛠️ Technology Stack

- **Spring Boot 3.5.7**
- **Spring Data JPA**
- **Spring Security**
- **MySQL** (database)
- **Maven** (build tool)
- **JWT** (authentication)
- **Lombok** (reducing boilerplate)

## 📁 Project Structure

```
attendence-microservice/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/attendence/attendence_microservice/
│   │   │       ├── config/         # Security configuration
│   │   │       ├── model/         # Entity models
│   │   │       ├── repository/    # JPA repositories
│   │   │       ├── service/      # Business logic
│   │   │       ├── util/         # Utilities (JWT, DTO mapper)
│   │   │       └── web/          # REST controllers and DTOs
│   │   └── resources/
│   │       └── application.properties
│   └── test/                      # Test files
└── pom.xml
```

## 🐛 Troubleshooting

### Database Connection Issues
- Verify MySQL is running: `mysql -u root -p`
- Check database credentials in `application.properties`
- Ensure the database exists or `createDatabaseIfNotExist=true` is set

### JWT Authentication Issues
- **Most common issue**: JWT secret mismatch between microservice and main application
- Verify both applications use the **exact same** JWT secret
- Check that the secret is at least 256 bits long
- Ensure the main application is sending the JWT token in requests

### Port Already in Use
- Change the port in `application.properties`: `server.port=8082`
- Update the main application's microservice URL accordingly
- Or stop the process using port 8081

### 403 Forbidden Errors
- This is **expected** when accessing endpoints directly from a browser
- The microservice requires JWT authentication
- Use the main application to interact with the microservice, or include a valid JWT token in API requests

## 📝 Notes

- The application uses `spring.jpa.hibernate.ddl-auto=update`, which automatically creates/updates database schema
- For production, consider using `validate` or `none` and manage schema migrations properly
- Database credentials are currently in `application.properties` - use environment variables or a secrets manager for production
- This is an **internal microservice** - it's not designed for direct browser access

## 🔗 Related Repository

Main Application: [OnlineNotebook](https://github.com/tgadzhalov/notebook)

## 📄 License

This project is part of a learning exercise.

## 👤 Author

tgadzhalov

