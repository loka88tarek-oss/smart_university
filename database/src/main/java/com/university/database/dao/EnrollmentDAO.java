package com.university.database.dao;

import com.university.common.model.ClassListEntryDTO;
import com.university.common.model.EnrollmentDTO;
import com.university.database.DaoException;
import com.university.database.RegistrationResult;
import java.util.List;

public interface EnrollmentDAO {

    /** NOT_FOUND, ALREADY_REGISTERED, COURSE_FULL */
    RegistrationResult register(int studentId, int courseId) throws DaoException;

    /** Returns the available seats after the drop. NOT_FOUND */
    int drop(int studentId, int courseId) throws DaoException;

    List<EnrollmentDTO> getStudentEnrollments(int studentId, boolean includeDropped) throws DaoException;

    /** ENROLLED students only. */
    List<ClassListEntryDTO> getClassList(int courseId) throws DaoException;

    /** NOT_FOUND */
    int getCourseIdOfEnrollment(int enrollmentId) throws DaoException;
}
