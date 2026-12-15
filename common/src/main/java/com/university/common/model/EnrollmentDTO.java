package com.university.common.model;

/** Returned by GET_MY_COURSES. */
public class EnrollmentDTO {
    public int enrollmentId;
    public int courseId;
    public String courseName;
    public String instructorName;
    public String schedule;
    public String enrollmentDate;  // yyyy-MM-dd
    public String status;          // ENROLLED | DROPPED

    public EnrollmentDTO() { }

    public EnrollmentDTO(int enrollmentId, int courseId, String courseName, String instructorName,
                         String schedule, String enrollmentDate, String status) {
        this.enrollmentId = enrollmentId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.instructorName = instructorName;
        this.schedule = schedule;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
    }
}
