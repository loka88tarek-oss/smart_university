package com.university.database.dao.jdbc;

import com.university.common.model.GradeDTO;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;
import com.university.database.dao.GradeDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcGradeDAO implements GradeDAO {

    private static final String SELECT =
            "SELECT e.enrollment_id, e.course_id, c.course_name, g.grade, g.remarks "
            + "FROM Enrollments e "
            + "JOIN Courses c ON c.course_id = e.course_id "
            + "LEFT JOIN Grades g ON g.enrollment_id = e.enrollment_id ";

    private static GradeDTO map(ResultSet rs) throws SQLException {
        return new GradeDTO(
                rs.getInt("enrollment_id"),
                rs.getInt("course_id"),
                rs.getString("course_name"),
                Db.getDouble(rs, "grade"),
                rs.getString("remarks"));
    }

    @Override
    public List<GradeDTO> getStudentGrades(int studentId) throws DaoException {
        return Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    SELECT + "WHERE e.student_id = ? AND e.status = 'ENROLLED' ORDER BY c.course_name")) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    List<GradeDTO> list = new ArrayList<>();
                    while (rs.next()) {
                        list.add(map(rs));
                    }
                    return list;
                }
            }
        });
    }

    @Override
    public GradeDTO saveGrade(int enrollmentId, double grade, String remarks) throws DaoException {
        if (grade < 0 || grade > 100) {
            throw new DaoException(ErrorCode.VALIDATION_ERROR, "Grade must be between 0 and 100");
        }
        return Db.transaction(con -> {
            String status;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT status FROM Enrollments WHERE enrollment_id = ? FOR UPDATE")) {
                ps.setInt(1, enrollmentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DaoException(ErrorCode.NOT_FOUND, "Enrollment not found");
                    }
                    status = rs.getString(1);
                }
            }
            if (!"ENROLLED".equals(status)) {
                throw new DaoException(ErrorCode.CONFLICT, "Enrollment is not active");
            }
            boolean exists;
            try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Grades WHERE enrollment_id = ?")) {
                ps.setInt(1, enrollmentId);
                try (ResultSet rs = ps.executeQuery()) {
                    exists = rs.next();
                }
            }
            String sql = exists
                    ? "UPDATE Grades SET grade = ?, remarks = ? WHERE enrollment_id = ?"
                    : "INSERT INTO Grades (grade, remarks, enrollment_id) VALUES (?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, grade);
                ps.setString(2, remarks);
                ps.setInt(3, enrollmentId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE e.enrollment_id = ?")) {
                ps.setInt(1, enrollmentId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return map(rs);
                }
            }
        });
    }
}
