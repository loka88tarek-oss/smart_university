package com.university.common.model;

/** One row of the "courses" list returned by GET_REPORTS. */
public class CourseSummaryDTO {
    public int courseId;
    public String courseName;
    public String instructorName;
    public int capacity;
    public int enrolled;
    public int availableSeats;

    public CourseSummaryDTO() { }

    public CourseSummaryDTO(int courseId, String courseName, String instructorName,
                            int capacity, int enrolled) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.instructorName = instructorName;
        this.capacity = capacity;
        this.enrolled = enrolled;
        this.availableSeats = capacity - enrolled;
    }
}
