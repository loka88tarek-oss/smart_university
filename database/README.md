# database module

Owner: Person 1.

## Setup
1. Run `sql/schema.sql`, then `sql/sample_data.sql` in MySQL Workbench.
2. Copy `config.properties.example` to `config.properties` (repo root) and set `db.password`.
3. Run `SeedPasswords` once. Paste the printed UPDATE statements at the end of `sample_data.sql`.
4. Run the tests in `src/test/java` (they are skipped if the database is unreachable).

Sample logins: admin, instructor1, instructor2, student1, student2, student3. Password: 1234.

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
