package com.university.database.dao;

import com.university.common.model.UserDTO;
import com.university.database.DaoException;
import java.util.List;

public interface UserDAO {

    /** INVALID_CREDENTIALS */
    UserDTO authenticate(String username, String password) throws DaoException;

    /** NOT_FOUND */
    UserDTO getById(int userId) throws DaoException;

    /** role and keyword are optional filters. */
    List<UserDTO> findUsers(String role, String keyword) throws DaoException;

    /** DUPLICATE, VALIDATION_ERROR */
    UserDTO createUser(String username, String password, String fullName, String email,
                       String role, String department, Integer academicYear) throws DaoException;

    /** NOT_FOUND, DUPLICATE */
    UserDTO updateProfile(int userId, String fullName, String email) throws DaoException;

    /** department, academicYear and newPassword are optional. NOT_FOUND, DUPLICATE */
    UserDTO updateUser(int userId, String fullName, String email, String department,
                       Integer academicYear, String newPassword) throws DaoException;

    /** NOT_FOUND, CONFLICT */
    void deleteUser(int userId) throws DaoException;
}
