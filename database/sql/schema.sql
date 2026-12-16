CREATE DATABASE IF NOT EXISTS smart_university;
USE smart_university;

DROP TABLE IF EXISTS Grades;
DROP TABLE IF EXISTS Enrollments;
DROP TABLE IF EXISTS Courses;
DROP TABLE IF EXISTS Students;
DROP TABLE IF EXISTS Instructors;
DROP TABLE IF EXISTS Users;

CREATE TABLE Users (
  user_id       INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(64)  NOT NULL,
  full_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(100) NOT NULL UNIQUE,
  role          ENUM('STUDENT','INSTRUCTOR','ADMIN') NOT NULL
);

CREATE TABLE Students (
  student_id    INT AUTO_INCREMENT PRIMARY KEY,
  user_id       INT NOT NULL UNIQUE,
  department    VARCHAR(100) NOT NULL,
  academic_year INT NOT NULL CHECK (academic_year BETWEEN 1 AND 6),
  FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE TABLE Instructors (
  instructor_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id       INT NOT NULL UNIQUE,
  department    VARCHAR(100) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE TABLE Courses (
  course_id     INT AUTO_INCREMENT PRIMARY KEY,
  course_name   VARCHAR(100) NOT NULL,
  description   TEXT,
  department    VARCHAR(100) NOT NULL,
  schedule      VARCHAR(100) NOT NULL,
  capacity      INT NOT NULL CHECK (capacity >= 0),
  instructor_id INT NULL,
  FOREIGN KEY (instructor_id) REFERENCES Instructors(instructor_id) ON DELETE RESTRICT
);

CREATE TABLE Enrollments (
  enrollment_id   INT AUTO_INCREMENT PRIMARY KEY,
  student_id      INT NOT NULL,
  course_id       INT NOT NULL,
  enrollment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
  status          ENUM('ENROLLED','DROPPED') NOT NULL DEFAULT 'ENROLLED',
  UNIQUE (student_id, course_id),
  FOREIGN KEY (student_id) REFERENCES Students(student_id) ON DELETE RESTRICT,
  FOREIGN KEY (course_id)  REFERENCES Courses(course_id)   ON DELETE RESTRICT
);

CREATE TABLE Grades (
  grade_id      INT AUTO_INCREMENT PRIMARY KEY,
  enrollment_id INT NOT NULL UNIQUE,
  grade         DECIMAL(5,2) NOT NULL CHECK (grade BETWEEN 0 AND 100),
  remarks       VARCHAR(200),
  FOREIGN KEY (enrollment_id) REFERENCES Enrollments(enrollment_id) ON DELETE CASCADE
);
