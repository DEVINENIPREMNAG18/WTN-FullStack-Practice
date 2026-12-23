# LMS Capstone — Step 4: AssessmentService (8086) & CertificateService (8087) + Kafka Consumer

## 1. Extract into Capstone-Project
```powershell
Expand-Archive -Path "$env:USERPROFILE\Downloads\lms-step4-assessment-certificate.zip" -DestinationPath "C:\Projects\WTN-FullStack-Practice\Capstone-Project" -Force
```

## 2. Run the Final 2 Backend Services
```powershell
# Window 8 - Assessment Service (port 8086)
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\assessment-service
mvn test; mvn spring-boot:run

# Window 9 - Certificate Service (port 8087)
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\certificate-service
mvn test; mvn spring-boot:run
```

## 3. Verify All 8 Services on Eureka
Refresh `http://localhost:8761` -> you should see all 8 services `UP`:
`API-GATEWAY`, `AUTH-SERVICE`, `USER-SERVICE`, `COURSE-SERVICE`, `ENROLLMENT-SERVICE`, `CONTENT-SERVICE`, `ASSESSMENT-SERVICE`, `CERTIFICATE-SERVICE`.

Take a screenshot of Eureka for `Capstone-Project/documentation/screenshots/eureka-all-services.png`!
