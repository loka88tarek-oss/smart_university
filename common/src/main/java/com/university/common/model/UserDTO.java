package com.university.common.model;

/** Returned by LOGIN, GET_PROFILE, UPDATE_PROFILE, GET_USERS, CREATE_USER, UPDATE_USER. Never contains a password. */
public class UserDTO {
    public int userId;
    public String username;
    public String fullName;
    public String email;
    public String role;          // STUDENT | INSTRUCTOR | ADMIN
    public Integer profileId;    // studentId or instructorId; null for ADMIN
    public String department;
    public Integer academicYear; // students only

    public UserDTO() { }

    public UserDTO(int userId, String username, String fullName, String email, String role,
                   Integer profileId, String department, Integer academicYear) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.profileId = profileId;
        this.department = department;
        this.academicYear = academicYear;
    }
}
