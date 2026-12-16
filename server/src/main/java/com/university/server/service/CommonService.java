package com.university.server.service;

import com.google.gson.JsonObject;
import com.university.common.model.CourseDTO;
import com.university.common.model.UserDTO;
import com.university.database.DaoException;
import com.university.database.dao.CourseDAO;
import com.university.database.dao.UserDAO;

import java.util.List;

/** Operations available to any logged-in user. */
class CommonService {
    private final UserDAO users;
    private final CourseDAO courses;

    CommonService(UserDAO users, CourseDAO courses) {
        this.users = users;
        this.courses = courses;
    }

    UserDTO getProfile(UserDTO me) throws DaoException {
        return users.getById(me.userId);
    }

    UserDTO updateProfile(UserDTO me, JsonObject data) throws DaoException {
        return users.updateProfile(me.userId,
                Fields.text(data, "fullName"),
                Fields.email(Fields.text(data, "email")));
    }

    List<CourseDTO> getCourses(JsonObject data) throws DaoException {
        return courses.findCourses(
                Fields.optText(data, "keyword"),
                Fields.optText(data, "department"),
                Fields.optInt(data, "instructorId"),
                Boolean.parseBoolean(Fields.optText(data, "onlyAvailable")));
    }

    CourseDTO getCourseDetails(JsonObject data) throws DaoException {
        return courses.getCourse(Fields.integer(data, "courseId"));
    }
}
