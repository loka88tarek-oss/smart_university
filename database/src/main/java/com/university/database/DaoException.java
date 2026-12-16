package com.university.database;

import com.university.common.protocol.ErrorCode;
import java.sql.SQLException;

public class DaoException extends Exception {
    private final String code;

    public DaoException(String code, String message) {
        super(message);
        this.code = code;
    }

    public DaoException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /** One of the ErrorCode.* constants. */
    public String getCode() {
        return code;
    }

    public static DaoException db(SQLException e, String message) {
        switch (e.getErrorCode()) {
            case 1062:
                return new DaoException(ErrorCode.DUPLICATE, message, e);
            case 1451:
                return new DaoException(ErrorCode.CONFLICT, message, e);
            case 1452:
                return new DaoException(ErrorCode.NOT_FOUND, message, e);
            case 1406:
            case 3819:
                return new DaoException(ErrorCode.VALIDATION_ERROR, "Value is invalid or too long", e);
            default:
                return new DaoException(ErrorCode.DB_ERROR, "Database error", e);
        }
    }
}
