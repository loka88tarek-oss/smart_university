package com.university.common.protocol;

public final class Op {
    private Op() {}

    // Auth
    public static final String LOGIN = "LOGIN";
    public static final String LOGOUT = "LOGOUT";

    // Student and shared
    public static final String GET_PROFILE = "GET_PROFILE";
    public static final String UPDATE_PROFILE = "UPDATE_PROFILE";
    public static final String GET_COURSES = "GET_COURSES";
    public static final String GET_COURSE_DETAILS = "GET_COURSE_DETAILS";
    public static final String REGISTER_COURSE = "REGISTER_COURSE";
    public static final String DROP_COURSE = "DROP_COURSE";
    public static final String GET_MY_COURSES = "GET_MY_COURSES";
    public static final String VIEW_GRADES = "VIEW_GRADES";

    // Instructor
    public static final String GET_ASSIGNED_COURSES = "GET_ASSIGNED_COURSES";
    public static final String GET_COURSE_STUDENTS = "GET_COURSE_STUDENTS";
    public static final String UPDATE_GRADE = "UPDATE_GRADE";

    // Admin
    public static final String GET_USERS = "GET_USERS";
    public static final String CREATE_USER = "CREATE_USER";
    public static final String UPDATE_USER = "UPDATE_USER";
    public static final String DELETE_USER = "DELETE_USER";
    public static final String ADD_COURSE = "ADD_COURSE";
    public static final String UPDATE_COURSE = "UPDATE_COURSE";
    public static final String DELETE_COURSE = "DELETE_COURSE";
    public static final String ASSIGN_INSTRUCTOR = "ASSIGN_INSTRUCTOR";
    public static final String SET_CAPACITY = "SET_CAPACITY";
    public static final String GET_REPORTS = "GET_REPORTS";
}