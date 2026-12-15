package com.university.common.model;

/** One row of the "students" list returned by GET_COURSE_STUDENTS. */
public class ClassListEntryDTO {
    public int enrollmentId;
    public int studentId;
    public String fullName;
    public String email;
    public String department;
    public int academicYear;
    public Double grade;     // null if not graded yet
    public String remarks;

    public ClassListEntryDTO() { }

    public ClassListEntryDTO(int enrollmentId, int studentId, String fullName, String email,
                             String department, int academicYear, Double grade, String remarks) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.academicYear = academicYear;
        this.grade = grade;
        this.remarks = remarks;
    }
}
