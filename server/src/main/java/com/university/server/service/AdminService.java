package com.university.server.service;

import com.google.gson.JsonObject;
import com.university.common.model.CourseDTO;
import com.university.common.model.UserDTO;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;
import com.university.database.dao.CourseDAO;
import com.university.database.dao.ReportDAO;
import com.university.database.dao.UserDAO;

import java.util.List;
import java.util.Locale;
import java.util.Map;

class AdminService {
    private final UserDAO users;
    private final CourseDAO courses;
    private final ReportDAO reports;

    AdminService(UserDAO users, CourseDAO courses, ReportDAO reports) {
        this.users = users;
        this.courses = courses;
        this.reports = reports;
    }

    List<UserDTO> getUsers(JsonObject data) throws DaoException {
        return users.findUsers(Fields.optText(data, "role"), Fields.optText(data, "keyword"));
    }

    UserDTO createUser(JsonObject data) throws DaoException {
        String password = Fields.text(data, "password");
        if (password.length() < 6) throw Fields.invalid("Password must be at least 6 characters");
        return users.createUser(
                Fields.text(data, "username"),
                password,
                Fields.text(data, "fullName"),
                Fields.email(Fields.text(data, "email")),
                Fields.text(data, "role").toUpperCase(Locale.ROOT),
                Fields.optText(data, "department"),
                academicYear(data));
    }

    UserDTO updateUser(JsonObject data) throws DaoException {
        UserDTO old = users.getById(Fields.integer(data, "userId"));
        String newPassword = Fields.optText(data, "password");
        if (newPassword != null && !newPassword.isEmpty() && newPassword.length() < 6) {
            throw Fields.invalid("Password must be at least 6 characters");
        }
        return users.updateUser(old.userId,
                data.has("fullName") ? Fields.text(data, "fullName") : old.fullName,
                data.has("email") ? Fields.email(Fields.text(data, "email")) : old.email,
                Fields.optText(data, "department"),
                academicYear(data),
                newPassword);
    }

    void deleteUser(UserDTO me, JsonObject data) throws DaoException {
        int userId = Fields.integer(data, "userId");
        if (userId == me.userId) {
            throw new DaoException(ErrorCode.CONFLICT, "You cannot delete your own account");
        }
        users.deleteUser(userId);
    }

    CourseDTO addCourse(JsonObject data) throws DaoException {
        int capacity = Fields.integer(data, "capacity");
        if (capacity < 0) throw Fields.invalid("Capacity cannot be negative");
        return courses.addCourse(
                Fields.text(data, "courseName"),
                Fields.optText(data, "description"),
                Fields.text(data, "department"),
                Fields.text(data, "schedule"),
                capacity,
                Fields.optInt(data, "instructorId"));
    }

    /** Fields that are not sent keep their current value. Capacity has its own operation. */
    CourseDTO updateCourse(JsonObject data) throws DaoException {
        CourseDTO old = courses.getCourse(Fields.integer(data, "courseId"));
        return courses.updateCourse(old.courseId,
                data.has("courseName") ? Fields.text(data, "courseName") : old.courseName,
                data.has("description") ? Fields.optText(data, "description") : old.description,
                data.has("department") ? Fields.text(data, "department") : old.department,
                data.has("schedule") ? Fields.text(data, "schedule") : old.schedule);
    }

    void deleteCourse(JsonObject data) throws DaoException {
        courses.deleteCourse(Fields.integer(data, "courseId"));
    }

    /** instructorId is UserDTO.profileId, not userId. */
    CourseDTO assignInstructor(JsonObject data) throws DaoException {
        return courses.assignInstructor(
                Fields.integer(data, "courseId"), Fields.integer(data, "instructorId"));
    }

    CourseDTO setCapacity(JsonObject data) throws DaoException {
        return courses.setCapacity(
                Fields.integer(data, "courseId"), Fields.integer(data, "capacity"));
    }

    Map<String, Object> getReports() throws DaoException {
        return Map.of("totals", reports.getTotals(), "courses", reports.getCourseSummaries());
    }

    private static Integer academicYear(JsonObject data) throws DaoException {
        Integer year = Fields.optInt(data, "academicYear");
        if (year != null && (year < 1 || year > 6)) {
            throw Fields.invalid("Academic year must be between 1 and 6");
        }
        return year;
    }
}
