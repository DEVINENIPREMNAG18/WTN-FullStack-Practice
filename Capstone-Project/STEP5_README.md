# LMS Capstone — Step 5: React JS Role-Based Frontend (Port 5173)

## 1. Extract into Capstone-Project
```powershell
Expand-Archive -Path "$env:USERPROFILE\Downloads\lms-step5-react-frontend.zip" -DestinationPath "C:\Projects\WTN-FullStack-Practice\Capstone-Project" -Force
```

## 2. Install & Run Frontend
```powershell
cd C:\Projects\WTN-FullStack-Practice\Capstone-Project\frontend
npm install
npm run dev
```
Open **http://localhost:5173** in your browser!

## 3. End-to-End Viva Demo Flow (Matches Capstone Case Study #9)
1. **Register as INSTRUCTOR** (`Dr. Ravi Kumar`, `ravi.instructor@lms.edu`).
2. Go to **Courses -> + Create Course** -> create **Java Programming**.
3. Open **Java Programming -> Open Workspace**:
   - Upload a Video/Document under **Materials**.
   - Create a Quiz (`Java Core Quiz 1`, passing marks 60) under **Quizzes & Assignments**.
4. **Logout**, then **Register as STUDENT** (`Prem Nag`, `prem.student@lms.edu`).
5. Go to **Courses -> Enroll Now** on **Java Programming** (publishes Kafka `course-enrolled`).
6. Open **Java Programming -> Open Workspace**:
   - Submit the Quiz with score 85 (publishes Kafka `assessment-completed` -> auto-generates Certificate!).
   - Click **100%** on Progress Tracking (publishes Kafka `course-completed`).
   - Submit a 5-star review under **Feedback & Ratings**.
7. Open **Certificates & Kafka** -> show the generated Certificate (`LMS-2026-...`), verify its code, and show the Live Apache Kafka Event Feed!
