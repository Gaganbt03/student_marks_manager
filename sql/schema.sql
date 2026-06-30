-- =============================================================================
-- Student Result Management System — Database Setup Script
-- Run this script in MySQL Workbench or: mysql -u root -p < sql/schema.sql
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. Create database
-- -----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS student_result_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE student_result_db;

-- -----------------------------------------------------------------------------
-- 2. Create students table
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    usn       VARCHAR(20)  NOT NULL COMMENT 'University Seat Number / Roll Number',
    name      VARCHAR(100) NOT NULL COMMENT 'Student full name',
    marks1    INT          NOT NULL COMMENT 'Marks in subject 1 (0-100)',
    marks2    INT          NOT NULL COMMENT 'Marks in subject 2 (0-100)',
    marks3    INT          NOT NULL COMMENT 'Marks in subject 3 (0-100)',
    total     INT          NOT NULL COMMENT 'Sum of marks1 + marks2 + marks3',
    average   DECIMAL(5,2) NOT NULL COMMENT 'Average of three subjects',
    grade     CHAR(1)      NOT NULL COMMENT 'Letter grade: A, B, C, D, F',
    created_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (usn),
    CONSTRAINT chk_marks1 CHECK (marks1 BETWEEN 0 AND 100),
    CONSTRAINT chk_marks2 CHECK (marks2 BETWEEN 0 AND 100),
    CONSTRAINT chk_marks3 CHECK (marks3 BETWEEN 0 AND 100),
    CONSTRAINT chk_grade  CHECK (grade IN ('A', 'B', 'C', 'D', 'F'))
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 3. Insert sample records
-- -----------------------------------------------------------------------------
INSERT INTO students (usn, name, marks1, marks2, marks3, total, average, grade) VALUES
('1CR20CS001', 'Arjun Sharma',   88, 92, 85, 265, 88.33, 'B'),
('1CR20CS002', 'Priya Nair',     95, 91, 93, 279, 93.00, 'A'),
('1CR20CS003', 'Rahul Verma',    72, 68, 75, 215, 71.67, 'C'),
('1CR20CS004', 'Sneha Reddy',    55, 62, 58, 175, 58.33, 'F'),
('1CR20CS005', 'Karthik Iyer',   81, 79, 84, 244, 81.33, 'B');

-- -----------------------------------------------------------------------------
-- 4. Verify data
-- -----------------------------------------------------------------------------
SELECT usn, name, marks1, marks2, marks3, total, average, grade
FROM students
ORDER BY usn;
