-- ============================================================
-- Seed Data for Daily Labs and Capstone Microservices
-- ============================================================

USE studentdb;
INSERT IGNORE INTO students (name, email, department, cgpa) VALUES
('Aarav Sharma', 'aarav.sharma@university.edu', 'CSE', 8.95),
('Priya Reddy', 'priya.reddy@university.edu', 'ECE', 9.20),
('Rohan Verma', 'rohan.verma@university.edu', 'IT', 8.40);

USE sms_student_db;
INSERT IGNORE INTO students (roll_number, name, email, department, semester, phone) VALUES
('21CSE001', 'Aarav Sharma', 'aarav.sharma@university.edu', 'CSE', 6, '9876543210'),
('21ECE002', 'Priya Reddy', 'priya.reddy@university.edu', 'ECE', 6, '9876543211'),
('21IT003', 'Rohan Verma', 'rohan.verma@university.edu', 'IT', 4, '9876543212');

USE sms_course_db;
INSERT IGNORE INTO courses (course_code, title, department, faculty_name, credits) VALUES
('CS301', 'Spring Boot Microservices', 'CSE', 'Dr. Kavitha Rao', 4),
('CS302', 'Distributed Systems & Kafka', 'CSE', 'Prof. Rajesh Kumar', 4),
('EC305', 'Embedded IoT Architecture', 'ECE', 'Dr. Suresh Babu', 3);

INSERT IGNORE INTO enrollments (student_id, course_id, course_code, course_title) VALUES
(1, 1, 'CS301', 'Spring Boot Microservices'),
(1, 2, 'CS302', 'Distributed Systems & Kafka'),
(2, 3, 'EC305', 'Embedded IoT Architecture');

USE sms_marks_db;
INSERT IGNORE INTO marks (student_id, course_code, internal_marks, external_marks, total_marks, grade) VALUES
(1, 'CS301', 36, 54, 90, 'O'),
(1, 'CS302', 34, 49, 83, 'A+'),
(2, 'EC305', 38, 55, 93, 'O');

INSERT IGNORE INTO attendance (student_id, course_code, present) VALUES
(1, 'CS301', TRUE),
(1, 'CS301', TRUE),
(1, 'CS302', TRUE),
(2, 'EC305', TRUE);
