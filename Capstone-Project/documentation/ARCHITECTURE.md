# LMS System Architecture

```mermaid
flowchart TB
    UI["React JS + Vite Frontend (5173)"] --> GW["Spring Cloud API Gateway (8080)<br/>CORS + JWT GlobalFilter"]
    GW --> EU["Netflix Eureka Server (8761)"]

    GW --> AUTH["auth-service (8085)<br/>lms_auth_db"]
    GW --> USER["user-service (8081)<br/>lms_user_db"]
    GW --> COURSE["course-service (8082)<br/>lms_course_db"]
    GW --> ENR["enrollment-service (8083)<br/>lms_enrollment_db<br/>OpenFeign + Resilience4J"]
    GW --> CONTENT["content-service (8084)<br/>lms_content_db"]
    GW --> ASSESS["assessment-service (8086)<br/>lms_assessment_db"]
    GW --> CERT["certificate-service (8087)<br/>lms_certificate_db"]

    ENR -- "OpenFeign + CircuitBreaker" --> COURSE
    ENR -- "course-enrolled / course-completed" --> KAFKA["Apache Kafka Broker (9092)"]
    ASSESS -- "assessment-completed" --> KAFKA
    KAFKA -- "@KafkaListener" --> CERT
```

## Microservices & Isolated Databases

| Service | Port | MySQL Schema | Core Responsibilities |
| :--- | :--- | :--- | :--- |
| `eureka-server` | `8761` | — | Service Discovery Dashboard |
| `api-gateway` | `8080` | — | Request Routing, CORS, JWT Validation & Header Propagation |
| `auth-service` | `8085` | `lms_auth_db` | Register/Login, BCrypt Hashing, JWT Generation, RBAC (`ADMIN`, `INSTRUCTOR`, `STUDENT`) |
| `user-service` | `8081` | `lms_user_db` | Student/Instructor/Admin Profile Management |
| `course-service` | `8082` | `lms_course_db` | Course CRUD, Search/Pagination, Feedback & Ratings |
| `enrollment-service` | `8083` | `lms_enrollment_db` | Enrollments, Progress Tracking (0–100%), OpenFeign, Resilience4J Circuit Breaker, Kafka Producer |
| `content-service` | `8084` | `lms_content_db` | Video/Document Link & Local Multipart File Uploads |
| `assessment-service` | `8086` | `lms_assessment_db` | Assignments, Quizzes, Grading, Kafka Producer |
| `certificate-service` | `8087` | `lms_certificate_db` | Kafka Consumer, Auto Certificate Generation (`LMS-2026-...`), Verification & Event Notification Log |
| `frontend` (React) | `5173` | — | Role-based UI with Protected Routes, Dashboards, Workspace & Live Kafka Event Feed |

## Apache Kafka Event Flow
1. Student enrolls in a course -> `enrollment-service` publishes JSON to `course-enrolled` -> `certificate-service` logs notification.
2. Student passes a quiz or assignment -> `assessment-service` publishes JSON to `assessment-completed` -> `certificate-service` issues a certificate record.
3. Student reaches 100% progress -> `enrollment-service` publishes JSON to `course-completed` -> `certificate-service` ensures a unique certificate exists and logs notification.
