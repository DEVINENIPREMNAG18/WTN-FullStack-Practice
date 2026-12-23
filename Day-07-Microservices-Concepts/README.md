# Day 07–14 — Spring Boot Microservices, Eureka, Gateway, Resilience4J & Kafka

This lab section maps directly to the Wipro WTN Backend Microservices exercises and is demonstrated live in `../Capstone-Project/`:

| Lab Exercise | Implementation in This Repo |
| :--- | :--- |
| Monolith vs Microservices Architecture | `README.md` below + `../Capstone-Project/documentation/ARCHITECTURE.md` |
| Independent Spring Boot Services | `../Capstone-Project/user-service` (8081), `course-service` (8082), `enrollment-service` (8083), `content-service` (8084), `auth-service` (8085), `assessment-service` (8086), `certificate-service` (8087) |
| Netflix Eureka Discovery Server | `../Capstone-Project/eureka-server` (`http://localhost:8761`) |
| SpringCloud LoadBalancer & OpenFeign | `../Capstone-Project/enrollment-service/src/main/java/com/lms/enrollment/client/CourseClient.java` |
| Spring Cloud API Gateway | `../Capstone-Project/api-gateway` (`http://localhost:8080`) |
| Circuit Breaker with Resilience4J | `../Capstone-Project/enrollment-service/src/main/java/com/lms/enrollment/service/CourseLookupService.java` (`http://localhost:8083/actuator/circuitbreakers`) |
| Apache Kafka Producer & Consumer | `enrollment-service` & `assessment-service` (Producers) -> `course-enrolled`, `course-completed`, `assessment-completed` -> `certificate-service` (Consumer) |
| Swagger / OpenAPI Documentation | Available on ports 8081–8087 at `/swagger-ui.html` |
| JUnit 5 & Mockito Testing | `src/test/` inside every microservice |

## Monolithic vs Microservices Comparison

| Aspect | Monolithic Architecture | Microservices Architecture |
| :--- | :--- | :--- |
| Deployment | Single WAR/JAR artifact | Independent deployable services |
| Database | Shared single database | Database-per-service isolation (`lms_*_db`) |
| Scaling | Scale entire application together | Scale high-load services independently |
| Fault Isolation | One failure can crash entire app | Resilience4J circuit breakers isolate failures |
| Communication | In-memory method calls | REST / OpenFeign / Apache Kafka events |
