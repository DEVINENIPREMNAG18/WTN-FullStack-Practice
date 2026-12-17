-- ============================================================
-- Student Management System - Complete MySQL Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS studentdb;
CREATE DATABASE IF NOT EXISTS studentdb_adv;
CREATE DATABASE IF NOT EXISTS sms_auth_db;
CREATE DATABASE IF NOT EXISTS sms_student_db;
CREATE DATABASE IF NOT EXISTS sms_course_db;
CREATE DATABASE IF NOT EXISTS sms_marks_db;

USE studentdb;
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    department VARCHAR(60) NOT NULL,
    cgpa DOUBLE,
    enrollment_date DATE DEFAULT (CURRENT_DATE)
);

USE sms_auth_db;
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','FACULTY','STUDENT') NOT NULL DEFAULT 'STUDENT'
);

USE sms_student_db;
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department VARCHAR(80) NOT NULL,
    semester INT DEFAULT 1,
    phone VARCHAR(20),
    admission_date DATE DEFAULT (CURRENT_DATE)
);

USE sms_course_db;
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    department VARCHAR(80) NOT NULL,
    faculty_name VARCHAR(120),
    credits INT DEFAULT 4
);

CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    course_code VARCHAR(20),
    course_title VARCHAR(150),
    enrolled_date DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

USE sms_marks_db;
CREATE TABLE IF NOT EXISTS marks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    internal_marks INT CHECK (internal_marks BETWEEN 0 AND 40),
    external_marks INT CHECK (external_marks BETWEEN 0 AND 60),
    total_marks INT,
    grade VARCHAR(5)
);

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    date DATE DEFAULT (CURRENT_DATE),
    present BOOLEAN NOT NULL DEFAULT TRUE
);
