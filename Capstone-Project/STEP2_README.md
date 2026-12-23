# LMS Capstone — Step 2: UserService (8081) & CourseService (8082)

## 1. Extract into Capstone-Project
```powershell
Expand-Archive -Path "$env:USERPROFILE\Downloads\lms-step2-user-course.zip" -DestinationPath "C:\Projects\WTN-FullStack-Practice\Capstone-Project" -Force
```

## 2. Run Both Services (Keep Step 1 services running)
```powershell
# Window 4 - User Service (port 8081)
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\user-service
mvn test
mvn spring-boot:run

# Window 5 - Course Service (port 8082)
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\course-service
mvn test
mvn spring-boot:run
```

## 3. Verify on Eureka & Test via API Gateway (with JWT)
1. Check `http://localhost:8761` -> `USER-SERVICE` and `COURSE-SERVICE` show `UP`.
2. Register/Login an Instructor and create the Java Programming course:
```powershell
$auth = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -ContentType "application/json" -Body '{"fullName":"Dr. Ravi Kumar","email":"ravi.instructor@lms.edu","password":"password123","role":"INSTRUCTOR"}'
$headers = @{ Authorization = "Bearer $($auth.token)" }

Invoke-RestMethod -Uri "http://localhost:8080/api/courses" -Method Post -Headers $headers -ContentType "application/json" -Body '{"title":"Java Programming","description":"End-to-end Java, Spring Boot, and Microservices","category":"Programming","level":"INTERMEDIATE","durationHours":40,"instructorName":"Dr. Ravi Kumar"}'
```
