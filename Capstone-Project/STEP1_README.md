# LMS Capstone — Step 1: Foundation, Eureka, API Gateway & AuthService

## 1. Extract into Your Repository
Unzip this archive directly into:
`C:\Projects\WTN-FullStack-Practice\Capstone-Project\`

## 2. Start MySQL & Kafka (Docker)
If your existing MySQL container (`sms-mysql`) is already running on port 3306, you can simply run `database/lms_init.sql` against it:
```powershell
docker exec -i sms-mysql mysql -uroot -proot < database\lms_init.sql
```
Otherwise, start fresh LMS containers:
```powershell
docker compose up -d
```

## 3. Run the 3 Services (in separate terminals, in this order)
```powershell
# Terminal 1 - Eureka Server (http://localhost:8761)
cd eureka-server
mvn spring-boot:run

# Terminal 2 - Auth Service (http://localhost:8085/swagger-ui.html)
cd auth-service
mvn test
mvn spring-boot:run

# Terminal 3 - API Gateway (http://localhost:8080)
cd api-gateway
mvn spring-boot:run
```

## 4. Verify in Browser & Postman
1. Open **Eureka Dashboard**: `http://localhost:8761` -> confirm `API-GATEWAY` and `AUTH-SERVICE` are `UP`.
2. Open **Swagger UI**: `http://localhost:8085/swagger-ui.html`.
3. **Register an Instructor** via API Gateway (`POST http://localhost:8080/api/auth/register`):
```json
{
  "fullName": "Dr. Ravi Kumar",
  "email": "ravi.instructor@lms.edu",
  "password": "password123",
  "role": "INSTRUCTOR"
}
```
4. **Register a Student** (`POST http://localhost:8080/api/auth/register`):
```json
{
  "fullName": "Prem Nag",
  "email": "prem.student@lms.edu",
  "password": "password123",
  "role": "STUDENT"
}
```
5. **Login** (`POST http://localhost:8080/api/auth/login`) and save the returned JWT `token` for all Step 2+ requests.
