# database module

Owner: Person 1.

## Setup (from scratch)

Requirements: JDK 17+, Maven, and **MySQL 8.0.16 or newer** (older versions ignore the `CHECK` constraints).

1. Run `sql/schema.sql`, then `sql/sample_data.sql` (in this order) in MySQL Workbench or the command line:
   ```
   mysql -u root -p < database/sql/schema.sql
   mysql -u root -p < database/sql/sample_data.sql
   ```
   `schema.sql` drops and recreates every table, so run it again whenever you want a clean database.
   Do not run `sample_data.sql` twice without running `schema.sql` in between (duplicate key error).
2. Copy `config.properties.example` to `config.properties` (repo root) and set `db.password`
   (and `db.url` / `db.user` if your MySQL is not `root@localhost:3306`).
3. Build: `mvn clean install -DskipTests` from the repo root.
4. Run the tests in `src/test/java` (they are skipped if the database is unreachable).

`sample_data.sql` already contains the password hashes at its end, so nothing else is needed.
`SeedPasswords` is only needed if you change the sample users or want new hashes: it updates the
`Users` table directly and prints the same `UPDATE` statements, which you can paste at the end of `sample_data.sql`.

Sample logins: admin, instructor1, instructor2, student1, student2, student3. Password: 1234.

Sample data: 2 instructors, 3 students, 4 courses, 3 enrollments and 1 grade.
"Operating Systems" and "Computer Networks" have capacity 1, which is useful for testing the last-seat case.

## Contract for the services layer
Interfaces are in `com.university.database.dao`: UserDAO, CourseDAO, EnrollmentDAO, GradeDAO, ReportDAO.
Implementations are in `com.university.database.dao.jdbc` (Jdbc*DAO). Methods return the DTOs from `common`.

Every failure is a `DaoException`. `getCode()` returns an `ErrorCode.*` constant and `getMessage()` is safe to send to the client.

| Operation | DAO method |
|---|---|
| LOGIN | UserDAO.authenticate |
| GET_PROFILE | UserDAO.getById |
| UPDATE_PROFILE | UserDAO.updateProfile |
| GET_USERS | UserDAO.findUsers |
| CREATE_USER | UserDAO.createUser |
| UPDATE_USER | UserDAO.updateUser |
| DELETE_USER | UserDAO.deleteUser |
| GET_COURSES | CourseDAO.findCourses |
| GET_COURSE_DETAILS | CourseDAO.getCourse |
| GET_ASSIGNED_COURSES | CourseDAO.findCourses(null, null, instructorId, false) |
| ADD_COURSE | CourseDAO.addCourse |
| UPDATE_COURSE | CourseDAO.updateCourse |
| DELETE_COURSE | CourseDAO.deleteCourse |
| ASSIGN_INSTRUCTOR | CourseDAO.assignInstructor |
| SET_CAPACITY | CourseDAO.setCapacity |
| REGISTER_COURSE | EnrollmentDAO.register |
| DROP_COURSE | EnrollmentDAO.drop |
| GET_MY_COURSES | EnrollmentDAO.getStudentEnrollments |
| GET_COURSE_STUDENTS | EnrollmentDAO.getClassList (+ CourseDAO.getCourse for the totals) |
| VIEW_GRADES | GradeDAO.getStudentGrades |
| UPDATE_GRADE | GradeDAO.saveGrade (+ EnrollmentDAO.getCourseIdOfEnrollment for the instructor check) |
| GET_REPORTS | ReportDAO.getTotals + ReportDAO.getCourseSummaries |

Registration is one transaction: the course row is locked with `SELECT ... FOR UPDATE`, then duplicate and capacity are checked, then the enrollment is inserted. `UNIQUE (student_id, course_id)` is the last line of defence.
