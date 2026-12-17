# System Architecture — Student Management System

## Service Port Map

| Component | Port | Responsibility | Database / Broker |
| :--- | :--- | :--- | :--- |
| React JS Frontend | `5173` | Login, Registration, Dashboard, CRUD UI | Talks to `api-gateway` (`8080`) |
| API Gateway | `8080` | Central entry point, CORS, JWT verification | Eureka client |
| Eureka Server | `8761` | Service registry & discovery dashboard | — |
| Auth Service | `8085` | Registration, BCrypt login, JWT issuance, RBAC | `sms_auth_db` |
| Student Service | `8081` | Student CRUD, Pagination, OpenFeign, Resilience4J, Kafka Producer | `sms_student_db`, Kafka |
| Course Service | `8082` | Courses, Faculty, Departments, Enrollments | `sms_course_db` |
| Marks Service | `8083` | Internal/External Marks, Attendance, GPA Reports, Kafka Consumer | `sms_marks_db`, Kafka |

## Event-Driven Flow (Apache Kafka)
1. When a new student is created via `POST /api/students`, `student-service` publishes a `STUDENT_REGISTERED:<id>:<roll>:<email>` event to the `student-events` topic.
2. `marks-service` listens on `student-events` (`marks-service-group`) and logs/processes the onboarding event asynchronously.

## Resilience Pattern (Resilience4J)
`GET /api/students/{id}/profile` calls `course-service` and `marks-service` via OpenFeign wrapped in `@CircuitBreaker(name = "academicSummaryCB", fallbackMethod = "academicSummaryFallback")`. If either downstream service is stopped, the endpoint gracefully returns the student record with a `FALLBACK` status instead of failing with HTTP 500.
