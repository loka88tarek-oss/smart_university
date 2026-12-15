package com.university.database.dao.jdbc;

import com.university.common.model.UserDTO;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;
import com.university.database.PasswordUtil;
import com.university.database.dao.UserDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class JdbcUserDAO implements UserDAO {

    private static final String COLUMNS =
            "u.user_id, u.username, u.full_name, u.email, u.role, "
            + "COALESCE(s.student_id, i.instructor_id) AS profile_id, "
            + "COALESCE(s.department, i.department) AS department, s.academic_year ";

    private static final String FROM =
            "FROM Users u "
            + "LEFT JOIN Students s ON s.user_id = u.user_id "
            + "LEFT JOIN Instructors i ON i.user_id = u.user_id ";

    private static final String SELECT = "SELECT " + COLUMNS + FROM;

    private static UserDTO map(ResultSet rs) throws SQLException {
        return new UserDTO(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("role"),
                Db.getInteger(rs, "profile_id"),
                rs.getString("department"),
                Db.getInteger(rs, "academic_year"));
    }

    private static UserDTO requireById(Connection con, int userId) throws SQLException, DaoException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE u.user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DaoException(ErrorCode.NOT_FOUND, "User not found");
                }
                return map(rs);
            }
        }
    }

    @Override
    public UserDTO authenticate(String username, String password) throws DaoException {
        return Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT u.password_hash, " + COLUMNS + FROM + "WHERE u.username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !PasswordUtil.verify(password, rs.getString("password_hash"))) {
                        throw new DaoException(ErrorCode.INVALID_CREDENTIALS, "Invalid username or password");
                    }
                    return map(rs);
                }
            }
        });
    }

    @Override
    public UserDTO getById(int userId) throws DaoException {
        return Db.read(con -> requireById(con, userId));
    }

    @Override
    public List<UserDTO> findUsers(String role, String keyword) throws DaoException {
        return Db.read(con -> {
            StringBuilder sql = new StringBuilder(SELECT);
            List<Object> params = new ArrayList<>();
            List<String> conditions = new ArrayList<>();
            if (!Db.isBlank(role)) {
                conditions.add("u.role = ?");
                params.add(role.trim());
            }
            if (!Db.isBlank(keyword)) {
                conditions.add("(u.username LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?)");
                String pattern = "%" + keyword.trim() + "%";
                params.add(pattern);
                params.add(pattern);
                params.add(pattern);
            }
            if (!conditions.isEmpty()) {
                sql.append("WHERE ").append(String.join(" AND ", conditions)).append(' ');
            }
            sql.append("ORDER BY u.role, u.full_name");
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    List<UserDTO> users = new ArrayList<>();
                    while (rs.next()) {
                        users.add(map(rs));
                    }
                    return users;
                }
            }
        });
    }

    @Override
    public UserDTO createUser(String username, String password, String fullName, String email,
                              String role, String department, Integer academicYear) throws DaoException {
        boolean student = "STUDENT".equals(role);
        boolean instructor = "INSTRUCTOR".equals(role);
        if (!student && !instructor && !"ADMIN".equals(role)) {
            throw new DaoException(ErrorCode.VALIDATION_ERROR, "Invalid role");
        }
        if ((student || instructor) && Db.isBlank(department)) {
            throw new DaoException(ErrorCode.VALIDATION_ERROR, "Department is required");
        }
        if (student && academicYear == null) {
            throw new DaoException(ErrorCode.VALIDATION_ERROR, "Academic year is required");
        }
        String hash = PasswordUtil.hash(password);
        return Db.transaction(con -> {
            int userId;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Users (username, password_hash, full_name, email, role) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, hash);
                ps.setString(3, fullName);
                ps.setString(4, email);
                ps.setString(5, role);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    userId = keys.getInt(1);
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "Username or email already exists");
            }
            try {
                if (student) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO Students (user_id, department, academic_year) VALUES (?,?,?)")) {
                        ps.setInt(1, userId);
                        ps.setString(2, department.trim());
                        ps.setInt(3, academicYear);
                        ps.executeUpdate();
                    }
                } else if (instructor) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO Instructors (user_id, department) VALUES (?,?)")) {
                        ps.setInt(1, userId);
                        ps.setString(2, department.trim());
                        ps.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "User profile could not be created");
            }
            return requireById(con, userId);
        });
    }

    @Override
    public UserDTO updateProfile(int userId, String fullName, String email) throws DaoException {
        return Db.transaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Users SET full_name = ?, email = ? WHERE user_id = ?")) {
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setInt(3, userId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw DaoException.db(e, "Email already in use");
            }
            return requireById(con, userId);
        });
    }

    @Override
    public UserDTO updateUser(int userId, String fullName, String email, String department,
                              Integer academicYear, String newPassword) throws DaoException {
        String newHash = Db.isBlank(newPassword) ? null : PasswordUtil.hash(newPassword);
        return Db.transaction(con -> {
            String role;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT role FROM Users WHERE user_id = ? FOR UPDATE")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DaoException(ErrorCode.NOT_FOUND, "User not found");
                    }
                    role = rs.getString(1);
                }
            }
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE Users SET full_name = ?, email = ? WHERE user_id = ?")) {
                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setInt(3, userId);
                    ps.executeUpdate();
                }
                if (newHash != null) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE Users SET password_hash = ? WHERE user_id = ?")) {
                        ps.setString(1, newHash);
                        ps.setInt(2, userId);
                        ps.executeUpdate();
                    }
                }
                if ("STUDENT".equals(role)) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE Students SET department = COALESCE(?, department), "
                            + "academic_year = COALESCE(?, academic_year) WHERE user_id = ?")) {
                        ps.setString(1, Db.isBlank(department) ? null : department.trim());
                        if (academicYear == null) {
                            ps.setNull(2, Types.INTEGER);
                        } else {
                            ps.setInt(2, academicYear);
                        }
                        ps.setInt(3, userId);
                        ps.executeUpdate();
                    }
                } else if ("INSTRUCTOR".equals(role)) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE Instructors SET department = COALESCE(?, department) WHERE user_id = ?")) {
                        ps.setString(1, Db.isBlank(department) ? null : department.trim());
                        ps.setInt(2, userId);
                        ps.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "Email already in use");
            }
            return requireById(con, userId);
        });
    }

    @Override
    public void deleteUser(int userId) throws DaoException {
        Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM Users WHERE user_id = ?")) {
                ps.setInt(1, userId);
                if (ps.executeUpdate() == 0) {
                    throw new DaoException(ErrorCode.NOT_FOUND, "User not found");
                }
            } catch (SQLException e) {
                throw DaoException.db(e, "User still has enrollments or assigned courses");
            }
            return null;
        });
    }
}
