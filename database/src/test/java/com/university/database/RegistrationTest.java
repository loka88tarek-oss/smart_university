package com.university.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.university.common.protocol.ErrorCode;
import com.university.database.dao.CourseDAO;
import com.university.database.dao.EnrollmentDAO;
import com.university.database.dao.UserDAO;
import com.university.database.dao.jdbc.JdbcCourseDAO;
import com.university.database.dao.jdbc.JdbcEnrollmentDAO;
import com.university.database.dao.jdbc.JdbcUserDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RegistrationTest {

    private static final EnrollmentDAO enrollments = new JdbcEnrollmentDAO();
    private static final CourseDAO courses = new JdbcCourseDAO();
    private static final UserDAO users = new JdbcUserDAO();
    private static final List<Integer> createdCourses = new ArrayList<>();
    private static int studentA;
    private static int studentB;

    @BeforeAll
    static void setUp() throws Exception {
        boolean available;
        try (Connection con = DBConnection.getConnection()) {
            available = con.isValid(2);
        } catch (Exception e) {
            available = false;
        }
        Assumptions.assumeTrue(available, "Database is not available");
        studentA = users.findUsers("STUDENT", "student2").get(0).profileId;
        studentB = users.findUsers("STUDENT", "student3").get(0).profileId;
    }

    @AfterAll
    static void cleanUp() throws Exception {
        if (createdCourses.isEmpty()) {
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            for (int courseId : createdCourses) {
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM Enrollments WHERE course_id = ?")) {
                    ps.setInt(1, courseId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM Courses WHERE course_id = ?")) {
                    ps.setInt(1, courseId);
                    ps.executeUpdate();
                }
            }
        }
    }

    private static int newCourse(int capacity) throws DaoException {
        int id = courses.addCourse("Test Course", null, "CS", "Mon 10:00-11:00", capacity, null).courseId;
        createdCourses.add(id);
        return id;
    }

    @Test
    void registerReducesAvailableSeats() throws Exception {
        int courseId = newCourse(2);
        RegistrationResult result = enrollments.register(studentA, courseId);
        assertEquals(1, result.availableSeats);
        assertEquals(1, courses.getCourse(courseId).enrolled);
    }

    @Test
    void registerTwiceIsRejected() throws Exception {
        int courseId = newCourse(2);
        enrollments.register(studentA, courseId);
        DaoException e = assertThrows(DaoException.class, () -> enrollments.register(studentA, courseId));
        assertEquals(ErrorCode.ALREADY_REGISTERED, e.getCode());
    }

    @Test
    void fullCourseIsRejected() throws Exception {
        int courseId = newCourse(1);
        enrollments.register(studentA, courseId);
        DaoException e = assertThrows(DaoException.class, () -> enrollments.register(studentB, courseId));
        assertEquals(ErrorCode.COURSE_FULL, e.getCode());
    }

    @Test
    void unknownCourseIsRejected() {
        DaoException e = assertThrows(DaoException.class, () -> enrollments.register(studentA, 999999));
        assertEquals(ErrorCode.NOT_FOUND, e.getCode());
    }

    @Test
    void dropFreesSeatAndAllowsReRegistration() throws Exception {
        int courseId = newCourse(1);
        enrollments.register(studentA, courseId);
        assertEquals(1, enrollments.drop(studentA, courseId));
        enrollments.register(studentB, courseId);
        DaoException e = assertThrows(DaoException.class, () -> enrollments.register(studentA, courseId));
        assertEquals(ErrorCode.COURSE_FULL, e.getCode());
    }

    @Test
    void dropWithoutRegistrationIsRejected() throws Exception {
        int courseId = newCourse(1);
        DaoException e = assertThrows(DaoException.class, () -> enrollments.drop(studentA, courseId));
        assertEquals(ErrorCode.NOT_FOUND, e.getCode());
    }

    @Test
    void onlyOneStudentGetsTheLastSeat() throws Exception {
        int courseId = newCourse(1);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Callable<String> first = () -> attempt(start, studentA, courseId);
        Callable<String> second = () -> attempt(start, studentB, courseId);
        Future<String> f1 = pool.submit(first);
        Future<String> f2 = pool.submit(second);
        start.countDown();
        List<String> results = Arrays.asList(f1.get(15, TimeUnit.SECONDS), f2.get(15, TimeUnit.SECONDS));
        pool.shutdown();
        assertTrue(results.contains("OK"));
        assertTrue(results.contains(ErrorCode.COURSE_FULL));
        assertEquals(1, courses.getCourse(courseId).enrolled);
    }

    private static String attempt(CountDownLatch start, int studentId, int courseId) throws InterruptedException {
        start.await();
        try {
            enrollments.register(studentId, courseId);
            return "OK";
        } catch (DaoException e) {
            return e.getCode();
        }
    }
}
