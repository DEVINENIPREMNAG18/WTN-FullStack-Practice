-- Learning Management System (LMS) - MySQL Schema Initialization
-- Creates isolated databases for all 7 LMS microservices

CREATE DATABASE IF NOT EXISTS lms_auth_db;
CREATE DATABASE IF NOT EXISTS lms_user_db;
CREATE DATABASE IF NOT EXISTS lms_course_db;
CREATE DATABASE IF NOT EXISTS lms_enrollment_db;
CREATE DATABASE IF NOT EXISTS lms_content_db;
CREATE DATABASE IF NOT EXISTS lms_assessment_db;
CREATE DATABASE IF NOT EXISTS lms_certificate_db;

-- Verify schemas
SHOW DATABASES LIKE 'lms_%';
