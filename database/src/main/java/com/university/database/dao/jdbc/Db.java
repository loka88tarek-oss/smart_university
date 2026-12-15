package com.university.database.dao.jdbc;

import com.university.database.DBConnection;
import com.university.database.DaoException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

final class Db {
    interface Work<T> {
        T run(Connection con) throws SQLException, DaoException;
    }

    private Db() { }

    static <T> T read(Work<T> work) throws DaoException {
        try (Connection con = DBConnection.getConnection()) {
            return work.run(con);
        } catch (SQLException e) {
            throw DaoException.db(e, "Database error");
        }
    }

    static <T> T transaction(Work<T> work) throws DaoException {
        try (Connection con = DBConnection.getConnection()) {
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            con.setAutoCommit(false);
            try {
                T result = work.run(con);
                con.commit();
                return result;
            } catch (SQLException | DaoException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DaoException.db(e, "Database error");
        }
    }

    static Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    static Double getDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
