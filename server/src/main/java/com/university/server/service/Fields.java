package com.university.server.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;

import java.math.BigDecimal;

/** Reads and validates request fields. Every failure is a VALIDATION_ERROR. */
final class Fields {
    private Fields() { }

    static DaoException invalid(String message) {
        return new DaoException(ErrorCode.VALIDATION_ERROR, message);
    }

    /** Trimmed string, or null if the field is absent. */
    static String optText(JsonObject data, String key) throws DaoException {
        JsonElement e = data.get(key);
        if (e == null || e.isJsonNull()) return null;
        if (!e.isJsonPrimitive()) throw invalid("Invalid value for " + key);
        return e.getAsString().trim();
    }

    static String text(JsonObject data, String key) throws DaoException {
        String value = optText(data, key);
        if (value == null || value.isEmpty()) throw invalid(key + " is required");
        return value;
    }

    static Integer optInt(JsonObject data, String key) throws DaoException {
        String value = optText(data, key);
        if (value == null || value.isEmpty()) return null;
        try {
            return new BigDecimal(value).intValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw invalid(key + " must be a whole number");
        }
    }

    static int integer(JsonObject data, String key) throws DaoException {
        Integer value = optInt(data, key);
        if (value == null) throw invalid(key + " is required");
        return value;
    }

    static double number(JsonObject data, String key) throws DaoException {
        try {
            return new BigDecimal(text(data, key)).doubleValue();
        } catch (NumberFormatException e) {
            throw invalid(key + " must be a number");
        }
    }

    static String email(String value) throws DaoException {
        if (!value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw invalid("Invalid email address");
        return value;
    }
}
