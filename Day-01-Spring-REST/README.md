# Day 01 — Spring Boot REST API (`/students`)

Implements in-memory CRUD REST endpoints using Spring Boot Web.

## Run
```bash
mvn spring-boot:run
```
Server starts on `http://localhost:8081`.

## Endpoints
- `GET /students` — List all students
- `GET /students/{id}` — Fetch student by ID
- `POST /students` — Create a new student
- `PUT /students/{id}` — Update student details
- `DELETE /students/{id}` — Delete student
