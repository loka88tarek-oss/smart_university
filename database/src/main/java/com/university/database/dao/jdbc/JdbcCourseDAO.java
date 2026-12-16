package com.university.database.dao.jdbc;

import com.university.common.model.CourseDTO;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;
import com.university.database.dao.CourseDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class JdbcCourseDAO implements CourseDAO {

    private static final String ENROLLED_COUNT =
            "(SELECT COUNT(*) FROM Enrollments e WHERE e.course_id = c.course_id AND e.status = 'ENROLLED')";

    private static final String SELECT =
            "SELECT c.course_id, c.course_name, c.description, c.department, c.schedule, c.capacity, "
            + ENROLLED_COUNT + " AS enrolled, c.instructor_id, u.full_name AS instructor_name "
            + "FROM Courses c "
            + "LEFT JOIN Instructors i ON i.instructor_id = c.instructor_id "
            + "LEFT JOIN Users u ON u.user_id = i.user_id ";

    private static CourseDTO map(ResultSet rs) throws SQLException {
        return new CourseDTO(
                rs.getInt("course_id"),
                rs.getString("course_name"),
                rs.getString("description"),
                rs.getString("department"),
                rs.getString("schedule"),
                rs.getInt("capacity"),
                rs.getInt("enrolled"),
                Db.getInteger(rs, "instructor_id"),
                rs.getString("instructor_name"));
    }

    private static CourseDTO requireById(Connection con, int courseId) throws SQLException, DaoException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE c.course_id = ?")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DaoException(ErrorCode.NOT_FOUND, "Course not found");
                }
                return map(rs);
            }
        }
    }

    @Override
    public List<CourseDTO> findCourses(String keyword, String department, Integer instructorId,
                                       boolean onlyAvailable) throws DaoException {
        return Db.read(con -> {
            StringBuilder sql = new StringBuilder(SELECT);
            List<Object> params = new ArrayList<>();
            List<String> conditions = new ArrayList<>();
            if (!Db.isBlank(keyword)) {
                conditions.add("(c.course_name LIKE ? OR u.full_name LIKE ?)");
                String pattern = "%" + keyword.trim() + "%";
                params.add(pattern);
                params.add(pattern);
            }
            if (!Db.isBlank(department)) {
                conditions.add("c.department = ?");
                params.add(department.trim());
            }
            if (instructorId != null) {
                conditions.add("c.instructor_id = ?");
                params.add(instructorId);
            }
            if (onlyAvailable) {
                conditions.add("c.capacity > " + ENROLLED_COUNT);
            }
            if (!conditions.isEmpty()) {
                sql.append("WHERE ").append(String.join(" AND ", conditions)).append(' ');
            }
            sql.append("ORDER BY c.course_name");
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    List<CourseDTO> courses = new ArrayList<>();
                    while (rs.next()) {
                        courses.add(map(rs));
                    }
                    return courses;
                }
            }
        });
    }

    @Override
    public CourseDTO getCourse(int courseId) throws DaoException {
        return Db.read(con -> requireById(con, courseId));
    }

    @Override
    public CourseDTO addCourse(String courseName, String description, String department, String schedule,
                               int capacity, Integer instructorId) throws DaoException {
        return Db.transaction(con -> {
            int courseId;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Courses (course_name, description, department, schedule, capacity, instructor_id) "
                    + "VALUES (?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, courseName);
                ps.setString(2, description);
                ps.setString(3, department == null ? "" : department);
                ps.setString(4, schedule);
                ps.setInt(5, capacity);
                if (instructorId == null) {
                    ps.setNull(6, Types.INTEGER);
                } else {
                    ps.setInt(6, instructorId);
                }
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    courseId = keys.getInt(1);
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "Instructor not found");
            }
            return requireById(con, courseId);
        });
    }

    @Override
    public CourseDTO updateCourse(int courseId, String courseName, String description, String department,
                                  String schedule) throws DaoException {
        return Db.transaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Courses SET course_name = ?, description = ?, department = COALESCE(?, department), "
                    + "schedule = ? WHERE course_id = ?")) {
                ps.setString(1, courseName);
                ps.setString(2, description);
                ps.setString(3, department);
                ps.setString(4, schedule);
                ps.setInt(5, courseId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw DaoException.db(e, "Course could not be updated");
            }
            return requireById(con, courseId);
        });
    }

    @Override
    public void deleteCourse(int courseId) throws DaoException {
        Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM Courses WHERE course_id = ?")) {
                ps.setInt(1, courseId);
                if (ps.executeUpdate() == 0) {
                    throw new DaoException(ErrorCode.NOT_FOUND, "Course not found");
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "Course still has enrollments");
            }
            return null;
        });
    }

    @Override
    public CourseDTO assignInstructor(int courseId, int instructorId) throws DaoException {
        return Db.transaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Courses SET instructor_id = ? WHERE course_id = ?")) {
                ps.setInt(1, instructorId);
                ps.setInt(2, courseId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw DaoException.db(e, "Instructor not found");
            }
            return requireById(con, courseId);
        });
    }

    @Override
    public CourseDTO setCapacity(int courseId, int capacity) throws DaoException {
        if (capacity < 0) {
            throw new DaoException(ErrorCode.VALIDATION_ERROR, "Capacity cannot be negative");
        }
        return Db.transaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT course_id FROM Courses WHERE course_id = ? FOR UPDATE")) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DaoException(ErrorCode.NOT_FOUND, "Course not found");
                    }
                }
            }
            int enrolled;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM Enrollments WHERE course_id = ? AND status = 'ENROLLED'")) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    enrolled = rs.getInt(1);
                }
            }
            if (capacity < enrolled) {
                throw new DaoException(ErrorCode.CONFLICT, "Capacity is lower than the number of enrolled students");
            }
            try (PreparedStatement ps = con.prepareStatement("UPDATE Courses SET capacity = ? WHERE course_id = ?")) {
                ps.setInt(1, capacity);
                ps.setInt(2, courseId);
                ps.executeUpdate();
            }
            return requireById(con, courseId);
        });
    }
}
