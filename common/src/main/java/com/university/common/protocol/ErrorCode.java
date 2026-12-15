package com.university.common.protocol;

public final class ErrorCode {
    private ErrorCode() {}

    public static final String INVALID_REQUEST = "INVALID_REQUEST";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String NOT_LOGGED_IN = "NOT_LOGGED_IN";
    public static final String NOT_AUTHORIZED = "NOT_AUTHORIZED";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String ALREADY_REGISTERED = "ALREADY_REGISTERED";
    public static final String COURSE_FULL = "COURSE_FULL";
    public static final String DUPLICATE = "DUPLICATE";
    public static final String CONFLICT = "CONFLICT";
    public static final String DB_ERROR = "DB_ERROR";
    public static final String SERVER_ERROR = "SERVER_ERROR";

}