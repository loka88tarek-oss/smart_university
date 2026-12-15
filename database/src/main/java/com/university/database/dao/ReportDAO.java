package com.university.database.dao;

import com.university.common.model.CourseSummaryDTO;
import com.university.database.DaoException;
import java.util.List;
import java.util.Map;

public interface ReportDAO {

    /** Keys: students, instructors, courses, enrollments (ENROLLED only). */
    Map<String, Integer> getTotals() throws DaoException;

    List<CourseSummaryDTO> getCourseSummaries() throws DaoException;
}
