package com.university.server.service;

import com.google.gson.JsonObject;
import com.university.common.model.EnrollmentDTO;
import com.university.common.model.GradeDTO;
import com.university.common.model.UserDTO;
import com.university.database.DaoException;
import com.university.database.RegistrationResult;
import com.university.database.dao.EnrollmentDAO;
import com.university.database.dao.GradeDAO;

import java.util.List;
import java.util.Map;

/** The student id always comes from the session, never from the request. */
class StudentService {
    private final EnrollmentDAO enrollments;
    private final GradeDAO grades;

    StudentService(EnrollmentDAO enrollments, GradeDAO grades) {
        this.enrollments = enrollments;
        this.grades = grades;
    }

    RegistrationResult register(UserDTO me, JsonObject data) throws DaoException {
        return enrollments.register(me.profileId, Fields.integer(data, "courseId"));
    }

    Map<String, Integer> drop(UserDTO me, JsonObject data) throws DaoException {
        int seats = enrollments.drop(me.profileId, Fields.integer(data, "courseId"));
        return Map.of("availableSeats", seats);
    }

    List<EnrollmentDTO> getMyCourses(UserDTO me) throws DaoException {
        return enrollments.getStudentEnrollments(me.profileId, false);
    }

    List<GradeDTO> viewGrades(UserDTO me) throws DaoException {
        return grades.getStudentGrades(me.profileId);
    }
}
