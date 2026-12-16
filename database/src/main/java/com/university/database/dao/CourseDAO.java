package com.university.database.dao;

import com.university.common.model.CourseDTO;
import com.university.database.DaoException;
import java.util.List;

public interface CourseDAO {

    /** All filters are optional. keyword matches course name or instructor name. */
    List<CourseDTO> findCourses(String keyword, String department, Integer instructorId,
                                boolean onlyAvailable) throws DaoException;

    /** NOT_FOUND */
    CourseDTO getCourse(int courseId) throws DaoException;

    /** NOT_FOUND (unknown instructor) */
    CourseDTO addCourse(String courseName, String description, String department, String schedule,
                        int capacity, Integer instructorId) throws DaoException;

    /** A null department keeps the current value. NOT_FOUND */
    CourseDTO updateCourse(int courseId, String courseName, String description, String department,
                           String schedule) throws DaoException;

    /** NOT_FOUND, CONFLICT */
    void deleteCourse(int courseId) throws DaoException;

    /** NOT_FOUND */
    CourseDTO assignInstructor(int courseId, int instructorId) throws DaoException;

    /** NOT_FOUND, CONFLICT (capacity lower than enrolled), VALIDATION_ERROR */
    CourseDTO setCapacity(int courseId, int capacity) throws DaoException;
}
