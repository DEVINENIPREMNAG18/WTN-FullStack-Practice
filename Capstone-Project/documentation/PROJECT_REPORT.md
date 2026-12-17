# Capstone Project Documentation — Student Management System

## 1. Problem Statement
Educational institutions manage student registration, course enrollments, attendance, and internal/external marks across disconnected spreadsheets. This project delivers a modular, cloud-native **Student Management System** built with **Spring Boot Microservices**, **Apache Kafka**, **Spring Security JWT**, **MySQL**, and **React JS**.

## 2. Core Functional Modules
1. **Authentication & RBAC (`auth-service`)**: Secure registration and login with BCrypt password hashing, JWT tokens, and `ADMIN`, `FACULTY`, and `STUDENT` roles.
2. **Student Profile Management (`student-service`)**: Paginated CRUD, search by name/department, aggregated academic profile view using OpenFeign + Resilience4J circuit breaker, and Kafka event publishing.
3. **Department, Course & Enrollment Management (`course-service`)**: Course catalog with assigned faculty and credits, plus student-to-course enrollment tracking.
4. **Marks, Attendance & Performance Reports (`marks-service`)**: Automated total marks (Internal 40 + External 60), letter grade assignment (`O` to `F`), attendance percentage, and estimated CGPA computation.
5. **Interactive Web Portal (`frontend`)**: React JS (Vite + React Router v6 + Axios) SPA with automatic JWT injection and role-aware navigation.

## 3. Testing & Verification
- **Unit & Web-Layer Tests**: Implemented in `Day-05-Spring-Testing` using JUnit 5, Mockito, and MockMvc.
- **API Verification**: Import `Student_Management_System_Postman_Collection.json` into Postman and run the Login request to auto-populate `{{jwt_token}}`.
- **OpenAPI Docs**: Each backend service exposes Swagger UI at `/swagger-ui.html`.
