# LMS Capstone — Step 3: EnrollmentService (8083) & ContentService (8084)

## 1. Extract into Capstone-Project
```powershell
Expand-Archive -Path "$env:USERPROFILE\Downloads\lms-step3-enrollment-content.zip" -DestinationPath "C:\Projects\WTN-FullStack-Practice\Capstone-Project" -Force
```

## 2. Run Both Services
```powershell
# Window 6 - Enrollment Service (port 8083)
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\enrollment-service
mvn test
mvn spring-boot:run

# Window 7 - Content Service (port 8084)
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\content-service
mvn test
mvn spring-boot:run
```

## 3. Verify OpenFeign, Resilience4J & Kafka
1. Open `http://localhost:8761` -> confirm `ENROLLMENT-SERVICE` and `CONTENT-SERVICE` are `UP`.
2. Check Circuit Breaker state: `http://localhost:8083/actuator/circuitbreakers` (starts `CLOSED`).
3. To demo Resilience4J fallback during viva: stop `course-service`, call `POST http://localhost:8080/api/enrollments` with a JWT, and observe the fallback course title returned without crashing!
