-- ============================================================
--  Student ID Card Generation System - Database Schema
--  Database: MySQL 8.x
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_id_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_id_system;

-- --------------------------------------------------------
-- Table: admins
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) DEFAULT 'Administrator',
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Default admin credentials  (username: admin / password: admin123)
INSERT IGNORE INTO admins (username, password, full_name)
VALUES ('admin', 'admin123', 'System Administrator');

-- --------------------------------------------------------
-- Table: students
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id  VARCHAR(20)  PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    course      VARCHAR(100) NOT NULL,
    year        VARCHAR(30)  NOT NULL,
    dob         DATE         NOT NULL,
    phone       VARCHAR(15)  NOT NULL,
    address     TEXT         NOT NULL,
    photo_path  VARCHAR(500) DEFAULT NULL,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- --------------------------------------------------------
-- Table: id_card_settings  (tracks last template chosen)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS id_card_settings (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    setting_key     VARCHAR(100) NOT NULL UNIQUE,
    setting_value   VARCHAR(500) NOT NULL
);

INSERT IGNORE INTO id_card_settings (setting_key, setting_value)
VALUES ('default_template', '1'),
       ('college_name',     'Springfield Institute of Technology'),
       ('college_tagline',  'Excellence in Education');

-- --------------------------------------------------------
-- Sample student data
-- --------------------------------------------------------
INSERT IGNORE INTO students (student_id, name, course, year, dob, phone, address, photo_path) VALUES
('STU1001', 'Arjun Sharma',    'B.Tech Computer Science', '3rd Year / 5th Semester', '2002-04-15', '9876543210', '12, MG Road, Bangalore, Karnataka - 560001', NULL),
('STU1002', 'Priya Reddy',     'B.Tech Electronics',      '2nd Year / 3rd Semester', '2003-07-22', '9123456789', '45, Jubilee Hills, Hyderabad, Telangana - 500033', NULL),
('STU1003', 'Ravi Kumar',      'BCA Data Science',        '1st Year / 1st Semester', '2004-01-10', '9988776655', '78, Anna Nagar, Chennai, Tamil Nadu - 600040', NULL),
('STU1004', 'Sneha Patel',     'B.Sc Mathematics',        '4th Year / 7th Semester', '2001-09-30', '9871234560', '23, C.G. Road, Ahmedabad, Gujarat - 380009', NULL),
('STU1005', 'Mohammed Iqbal',  'MBA Finance',             '2nd Year / 3rd Semester', '2000-12-05', '9900112233', '56, Park Street, Kolkata, West Bengal - 700016', NULL);

-- --------------------------------------------------------
-- View: student_summary
-- --------------------------------------------------------
CREATE OR REPLACE VIEW student_summary AS
SELECT
    student_id,
    name,
    course,
    year,
    phone,
    CASE WHEN photo_path IS NOT NULL THEN 'Yes' ELSE 'No' END AS has_photo,
    created_at
FROM students
ORDER BY created_at DESC;

-- ============================================================
-- END OF SCHEMA
-- ============================================================
