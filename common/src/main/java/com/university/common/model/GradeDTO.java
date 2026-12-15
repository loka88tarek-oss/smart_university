package com.university.common.model;

/** Returned by VIEW_GRADES and UPDATE_GRADE. */
public class GradeDTO {
    public int enrollmentId;
    public int courseId;
    public String courseName;
    public Double grade;     // 0-100, null if not graded yet
    public String remarks;

    public GradeDTO() { }

    public GradeDTO(int enrollmentId, int courseId, String courseName, Double grade, String remarks) {
        this.enrollmentId = enrollmentId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.grade = grade;
        this.remarks = remarks;
    }
}
