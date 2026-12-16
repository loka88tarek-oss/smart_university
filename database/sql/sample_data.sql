USE smart_university;

-- Placeholder hashes. Run SeedPasswords once and paste its output at the end of this file.
INSERT INTO Users (username, password_hash, full_name, email, role) VALUES
('admin',       'RUN_SeedPasswords', 'Admin User',      'admin@uni.edu', 'ADMIN'),
('instructor1', 'RUN_SeedPasswords', 'Dr. Ahmed Ali',   'ahmed@uni.edu', 'INSTRUCTOR'),
('instructor2', 'RUN_SeedPasswords', 'Dr. Sara Hassan', 'sara@uni.edu',  'INSTRUCTOR'),
('student1',    'RUN_SeedPasswords', 'Mona Samir',      's1@uni.edu',    'STUDENT'),
('student2',    'RUN_SeedPasswords', 'Omar Khaled',     's2@uni.edu',    'STUDENT'),
('student3',    'RUN_SeedPasswords', 'Nour Adel',       's3@uni.edu',    'STUDENT');

INSERT INTO Instructors (user_id, department) VALUES (2,'CS'), (3,'IT');
INSERT INTO Students (user_id, department, academic_year) VALUES (4,'CS',3), (5,'CS',3), (6,'IT',1);

INSERT INTO Courses (course_name, description, department, schedule, capacity, instructor_id) VALUES
('Databases',         'SQL and JDBC',       'CS', 'Sun/Tue 10:00-11:30', 30, 1),
('Java Programming',  'Intro to Java',      'CS', 'Mon/Wed 12:00-13:30', 30, 1),
('Operating Systems', 'Processes, memory',  'IT', 'Tue 09:00-11:00',      1, 2),
('Computer Networks', 'TCP/IP and sockets', 'IT', 'Wed 11:00-13:00',      1, 2);

INSERT INTO Enrollments (student_id, course_id) VALUES (1,1), (1,2), (2,1);
INSERT INTO Grades (enrollment_id, grade, remarks) VALUES (1, 95.50, 'Excellent');


UPDATE Users SET password_hash = '$2a$10$IzY2OJyLSsS.gTnIpC6fZeRVPgZZWeNtGouFUxK9kT00/4Zf3qB/i' WHERE username = 'admin';
UPDATE Users SET password_hash = '$2a$10$dmqUknoVeIBK7/z9cmeMA.6MCbbRkZl992hlTEEExuILePx0Iea7u' WHERE username = 'instructor1';
UPDATE Users SET password_hash = '$2a$10$DzAWKr.O45IXiLg//jCFmugtf9.Eat1a6pAdfuTTxCQKpHygu0D52' WHERE username = 'instructor2';
UPDATE Users SET password_hash = '$2a$10$L6IkxfVgFEGdG5s25NuNTekxx8ob1tdQTiVGC0SuiAxWSXO0dSp9K' WHERE username = 'student1';
UPDATE Users SET password_hash = '$2a$10$5.0Tg7s5L6tGqiDs9/VfOOqstxvvuzCdBHFo3IuubgCQdWike.K6S' WHERE username = 'student2';
UPDATE Users SET password_hash = '$2a$10$0bvXdOdmrmWkMCBRuey2muO72fK/GUjKdKWPLdT462NsKb9wX8gdK' WHERE username = 'student3';







