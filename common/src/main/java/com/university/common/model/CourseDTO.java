package com.university.common.model;

/** Returned by GET_COURSES, GET_COURSE_DETAILS, GET_ASSIGNED_COURSES, ADD_COURSE, UPDATE_COURSE, ASSIGN_INSTRUCTOR, SET_CAPACITY. */
public class CourseDTO {
    public int courseId;
    public String courseName;
    public String description;
    public String department;
    public String schedule;        // e.g. "Sun/Tue 10:00-11:30"
    public int capacity;
    public int enrolled;           // count of ENROLLED rows, computed in the query
    public int availableSeats;     // capacity - enrolled
    public Integer instructorId;   // may be null
    public String instructorName;  // may be null

    public CourseDTO() { }

    public CourseDTO(int courseId, String courseName, String description, String department,
                     String schedule, int capacity, int enrolled, Integer instructorId,
                     String instructorName) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.description = description;
        this.department = department;
        this.schedule = schedule;
        this.capacity = capacity;
        this.enrolled = enrolled;
        this.availableSeats = capacity - enrolled;
        this.instructorId = instructorId;
        this.instructorName = instructorName;
    }
}
