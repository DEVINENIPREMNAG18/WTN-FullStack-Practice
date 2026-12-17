# WTN-FullStack-Practice — Student Management System

Complete hands-on full-stack training repository covering **Day-01 to Day-06 lab exercises** and the **Microservices + React JS Capstone Project** for the **Student Management System**.

## Repository Structure

```text
WTN-FullStack-Practice/
├── Day-01-Spring-REST/          # Spring Boot CRUD REST API (In-Memory)
├── Day-02-Spring-Data-JPA/      # MySQL + Spring Data JPA CRUD (studentdb)
├── Day-03-JPA-Advanced/         # Pagination, Sorting, JPQL, 1:1, 1:N, M:N Relationships
├── Day-04-Exception-Handling/   # @Valid, Custom Exceptions, @RestControllerAdvice, Swagger/OpenAPI
├── Day-05-Spring-Testing/       # JUnit 5, Mockito Unit Tests & MockMvc Integration Tests
├── Day-06-React-Frontend/       # React JS (Vite + Axios) Lab Frontend
├── Capstone-Project/
│   ├── eureka-server/           # Port 8761 - Service Discovery
│   ├── api-gateway/             # Port 8080 - Spring Cloud Gateway + JWT Filter + CORS
│   ├── auth-service/            # Port 8085 - Spring Security 6 + JWT + RBAC
│   ├── student-service/         # Port 8081 - Student CRUD + OpenFeign + Resilience4J + Kafka Producer
│   ├── course-service/          # Port 8082 - Departments, Courses, Faculty & Enrollments
│   ├── marks-service/           # Port 8083 - Marks, Attendance, Reports + Kafka Consumer
│   ├── frontend/                # Port 5173 - React JS (Vite + Router + Axios + JWT)
│   ├── database/                # schema.sql & seed_data.sql
│   └── documentation/           # Postman Collection JSON, Architecture SVG, Docs
├── docker-compose.yml           # One-command MySQL 8 + Zookeeper + Kafka
└── README.md
```

## Prerequisites

- **Java 17+** (JDK 17 recommended)
- **Apache Maven 3.9+**
- **MySQL 8.0+** (or Docker Desktop to run `docker compose up -d`)
- **Node.js 18+** & **npm 9+**
- **Postman** (import `Capstone-Project/documentation/Student_Management_System_Postman_Collection.json`)

## Quick Start for Monday Review (Day-01 to Day-04)

1. Start MySQL (either locally or via `docker compose up -d mysql`) and run `Capstone-Project/database/schema.sql`.
2. Update `spring.datasource.username` / `spring.datasource.password` in each lab's `src/main/resources/application.properties` if your MySQL password is not `root`.
3. Run any day's project:
   ```bash
   cd Day-01-Spring-REST
   mvn spring-boot:run
   ```
4. Test endpoints in Postman or Swagger UI (`http://localhost:8084/swagger-ui.html` for Day-04) and save screenshots in each folder's `screenshots/` directory.

## Pushing to GitHub

```bash
git init
git add .
git commit -m "Initial commit: Day-01 to Day-06 labs and Student Management System Capstone"
git branch -M main
git remote add origin https://github.com/<your-username>/WTN-FullStack-Practice.git
git push -u origin main
```

## Capstone Startup Order

1. Start MySQL & Kafka: `docker compose up -d`
2. Start `eureka-server` (`8761`)
3. Start `auth-service` (`8085`), `course-service` (`8082`), `marks-service` (`8083`), `student-service` (`8081`)
4. Start `api-gateway` (`8080`)
5. Start React frontend (`5173`):
   ```bash
   cd Capstone-Project/frontend
   npm install
   npm run dev
   ```
