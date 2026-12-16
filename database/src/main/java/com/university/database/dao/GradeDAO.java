package com.university.database.dao;

import com.university.common.model.GradeDTO;
import com.university.database.DaoException;
import java.util.List;

public interface GradeDAO {

    /** One entry per ENROLLED course. grade is null if not graded yet. */
    List<GradeDTO> getStudentGrades(int studentId) throws DaoException;

    /** Inserts or updates. NOT_FOUND, CONFLICT (dropped enrollment), VALIDATION_ERROR */
    GradeDTO saveGrade(int enrollmentId, double grade, String remarks) throws DaoException;
}
