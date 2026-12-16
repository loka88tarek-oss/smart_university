package com.university.database.dao.jdbc;

import com.university.common.model.ClassListEntryDTO;
import com.university.common.model.EnrollmentDTO;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;
import com.university.database.RegistrationResult;
import com.university.database.dao.EnrollmentDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcEnrollmentDAO implements EnrollmentDAO {

    private static int lockCourseAndGetCapacity(Connection con, int courseId) throws SQLException, DaoException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT capacity FROM Courses WHERE course_id = ? FOR UPDATE")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DaoException(ErrorCode.NOT_FOUND, "Course not found");
                }
                return rs.getInt(1);
            }
        }
    }

    private static int countEnrolled(Connection con, int courseId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM Enrollments WHERE course_id = ? AND status = 'ENROLLED'")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public RegistrationResult register(int studentId, int courseId) throws DaoException {
        return Db.transaction(con -> {
            // 1. lock the course row so concurrent registrations are serialized
            int capacity = lockCourseAndGetCapacity(con, courseId);

            // 2. duplicate check
            Integer existingId = null;
            String status = null;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT enrollment_id, status FROM Enrollments WHERE student_id = ? AND course_id = ?")) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        existingId = rs.getInt(1);
                        status = rs.getString(2);
                    }
                }
            }
            if (existingId != null && "ENROLLED".equals(status)) {
                throw new DaoException(ErrorCode.ALREADY_REGISTERED, "You are already registered in this course");
            }

            // 3. capacity check
            int enrolled = countEnrolled(con, courseId);
            if (enrolled >= capacity) {
                throw new DaoException(ErrorCode.COURSE_FULL, "No seats available in this course");
            }

            // 4. insert a new enrollment or reactivate a dropped one
            int enrollmentId;
            try {
                if (existingId == null) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO Enrollments (student_id, course_id) VALUES (?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, studentId);
                        ps.setInt(2, courseId);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            enrollmentId = keys.getInt(1);
                        }
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE Enrollments SET status = 'ENROLLED', enrollment_date = NOW() "
                            + "WHERE enrollment_id = ?")) {
                        ps.setInt(1, existingId);
                        ps.executeUpdate();
                    }
                    enrollmentId = existingId;
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "Student not found");
            }
            return new RegistrationResult(enrollmentId, capacity - enrolled - 1);
        });
    }

    @Override
    public int drop(int studentId, int courseId) throws DaoException {
        return Db.transaction(con -> {
            int capacity = lockCourseAndGetCapacity(con, courseId);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Enrollments SET status = 'DROPPED' "
                    + "WHERE student_id = ? AND course_id = ? AND status = 'ENROLLED'")) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                if (ps.executeUpdate() == 0) {
                    throw new DaoException(ErrorCode.NOT_FOUND, "You are not registered in this course");
                }
            }
            return capacity - countEnrolled(con, courseId);
        });
    }

    @Override
    public List<EnrollmentDTO> getStudentEnrollments(int studentId, boolean includeDropped) throws DaoException {
        return Db.read(con -> {
            String sql = "SELECT e.enrollment_id, e.course_id, c.course_name, u.full_name AS instructor_name, "
                    + "c.schedule, DATE_FORMAT(e.enrollment_date, '%Y-%m-%d') AS enrollment_date, e.status "
                    + "FROM Enrollments e "
                    + "JOIN Courses c ON c.course_id = e.course_id "
                    + "LEFT JOIN Instructors i ON i.instructor_id = c.instructor_id "
                    + "LEFT JOIN Users u ON u.user_id = i.user_id "
                    + "WHERE e.student_id = ? "
                    + (includeDropped ? "" : "AND e.status = 'ENROLLED' ")
                    + "ORDER BY c.course_name";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    List<EnrollmentDTO> list = new ArrayList<>();
                    while (rs.next()) {
                        list.add(new EnrollmentDTO(
                                rs.getInt("enrollment_id"),
                                rs.getInt("course_id"),
                                rs.getString("course_name"),
                                rs.getString("instructor_name"),
                                rs.getString("schedule"),
                                rs.getString("enrollment_date"),
                                rs.getString("status")));
                    }
                    return list;
                }
            }
        });
    }

    @Override
    public List<ClassListEntryDTO> getClassList(int courseId) throws DaoException {
        return Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT e.enrollment_id, s.student_id, u.full_name, u.email, s.department, s.academic_year, "
                    + "g.grade, g.remarks "
                    + "FROM Enrollments e "
                    + "JOIN Students s ON s.student_id = e.student_id "
                    + "JOIN Users u ON u.user_id = s.user_id "
                    + "LEFT JOIN Grades g ON g.enrollment_id = e.enrollment_id "
                    + "WHERE e.course_id = ? AND e.status = 'ENROLLED' "
                    + "ORDER BY u.full_name")) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    List<ClassListEntryDTO> list = new ArrayList<>();
                    while (rs.next()) {
                        list.add(new ClassListEntryDTO(
                                rs.getInt("enrollment_id"),
                                rs.getInt("student_id"),
                                rs.getString("full_name"),
                                rs.getString("email"),
                                rs.getString("department"),
                                rs.getInt("academic_year"),
                                Db.getDouble(rs, "grade"),
                                rs.getString("remarks")));
                    }
                    return list;
                }
            }
        });
    }

    @Override
    public int getCourseIdOfEnrollment(int enrollmentId) throws DaoException {
        return Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT course_id FROM Enrollments WHERE enrollment_id = ?")) {
                ps.setInt(1, enrollmentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DaoException(ErrorCode.NOT_FOUND, "Enrollment not found");
                    }
                    return rs.getInt(1);
                }
            }
        });
    }
}
