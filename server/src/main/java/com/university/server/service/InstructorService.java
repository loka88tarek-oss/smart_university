package com.university.server.service;

import com.google.gson.JsonObject;
import com.university.common.model.ClassListEntryDTO;
import com.university.common.model.CourseDTO;
import com.university.common.model.GradeDTO;
import com.university.common.model.UserDTO;
import com.university.common.protocol.ErrorCode;
import com.university.database.DaoException;
import com.university.database.dao.CourseDAO;
import com.university.database.dao.EnrollmentDAO;
import com.university.database.dao.GradeDAO;

import java.util.List;
import java.util.Objects;

class InstructorService {
    private final CourseDAO courses;
    private final EnrollmentDAO enrollments;
    private final GradeDAO grades;

    InstructorService(CourseDAO courses, EnrollmentDAO enrollments, GradeDAO grades) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.grades = grades;
    }

    List<CourseDTO> getAssignedCourses(UserDTO me) throws DaoException {
        return courses.findCourses(null, null, me.profileId, false);
    }

    /** An instructor sees only their own courses; an admin sees any course. */
    List<ClassListEntryDTO> getCourseStudents(UserDTO me, JsonObject data) throws DaoException {
        int courseId = Fields.integer(data, "courseId");
        if ("INSTRUCTOR".equals(me.role)) requireOwnCourse(me, courseId);
        return enrollments.getClassList(courseId);
    }

    GradeDTO updateGrade(UserDTO me, JsonObject data) throws DaoException {
        int courseId = Fields.integer(data, "courseId");
        int studentId = Fields.integer(data, "studentId");
        double grade = Fields.number(data, "grade");
        if (grade < 0 || grade > 100) throw Fields.invalid("Grade must be between 0 and 100");
        requireOwnCourse(me, courseId);

        ClassListEntryDTO entry = enrollments.getClassList(courseId).stream()
                .filter(s -> s.studentId == studentId)
                .findFirst()
                .orElseThrow(() -> new DaoException(ErrorCode.NOT_FOUND,
                        "Student is not enrolled in this course"));

        // Keep the old remarks when the client does not send any.
        String remarks = Fields.optText(data, "remarks");
        return grades.saveGrade(entry.enrollmentId, grade, remarks == null ? entry.remarks : remarks);
    }

    private void requireOwnCourse(UserDTO me, int courseId) throws DaoException {
        if (!Objects.equals(courses.getCourse(courseId).instructorId, me.profileId)) {
            throw new DaoException(ErrorCode.NOT_AUTHORIZED, "This course is not assigned to you");
        }
    }
}
