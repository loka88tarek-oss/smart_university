package com.university.server.service;

import com.google.gson.JsonObject;
import com.university.common.model.UserDTO;
import com.university.common.protocol.ErrorCode;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import com.university.database.DaoException;
import com.university.database.dao.*;
import com.university.database.dao.jdbc.*;

import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Role checks and routing for every operation except LOGIN and LOGOUT.
 * Stateless, so one instance can be shared by all client threads.
 */
public class ServiceRouter {
    private static final Logger LOG = Logger.getLogger(ServiceRouter.class.getName());

    private static final Set<String> ANY = Set.of("STUDENT", "INSTRUCTOR", "ADMIN");
    private static final Set<String> STUDENT = Set.of("STUDENT");
    private static final Set<String> INSTRUCTOR = Set.of("INSTRUCTOR");
    private static final Set<String> STAFF = Set.of("INSTRUCTOR", "ADMIN");
    private static final Set<String> ADMIN = Set.of("ADMIN");

    private final CommonService common;
    private final StudentService student;
    private final InstructorService instructor;
    private final AdminService admin;

    public ServiceRouter() {
        this(new JdbcUserDAO(), new JdbcCourseDAO(), new JdbcEnrollmentDAO(),
                new JdbcGradeDAO(), new JdbcReportDAO());
    }

    public ServiceRouter(UserDAO users, CourseDAO courses, EnrollmentDAO enrollments,
                         GradeDAO grades, ReportDAO reports) {
        common = new CommonService(users, courses);
        student = new StudentService(enrollments, grades);
        instructor = new InstructorService(courses, enrollments, grades);
        admin = new AdminService(users, courses, reports);
    }

    /** user is the logged-in user from the session, or null. */
    public Response handle(Request request, UserDTO user) {
        int id = request.requestId;
        Set<String> allowed = allowedRoles(request.op);
        if (allowed == null) {
            return Response.error(id, ErrorCode.INVALID_REQUEST, "Unknown operation");
        }
        if (user == null) {
            return Response.error(id, ErrorCode.NOT_LOGGED_IN, "Please log in first");
        }
        if (user.role == null || !allowed.contains(user.role)) {
            return Response.error(id, ErrorCode.NOT_AUTHORIZED, "You are not allowed to do this");
        }
        try {
            JsonObject data = request.data == null ? new JsonObject() : request.data;
            return Response.ok(id, "OK", run(request.op, user, data));
        } catch (DaoException e) {
            if (ErrorCode.DB_ERROR.equals(e.getCode())) LOG.log(Level.SEVERE, request.op, e);
            return Response.error(id, e.getCode(), e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, request.op, e);
            return Response.error(id, ErrorCode.SERVER_ERROR, "Unexpected server error");
        }
    }

    private static Set<String> allowedRoles(String op) {
        if (op == null) return null;
        switch (op) {
            case Op.GET_PROFILE: case Op.UPDATE_PROFILE:
            case Op.GET_COURSES: case Op.GET_COURSE_DETAILS:
                return ANY;
            case Op.REGISTER_COURSE: case Op.DROP_COURSE:
            case Op.GET_MY_COURSES: case Op.VIEW_GRADES:
                return STUDENT;
            case Op.GET_ASSIGNED_COURSES: case Op.UPDATE_GRADE:
                return INSTRUCTOR;
            case Op.GET_COURSE_STUDENTS:
                return STAFF;
            case Op.GET_USERS: case Op.CREATE_USER: case Op.UPDATE_USER: case Op.DELETE_USER:
            case Op.ADD_COURSE: case Op.UPDATE_COURSE: case Op.DELETE_COURSE:
            case Op.ASSIGN_INSTRUCTOR: case Op.SET_CAPACITY: case Op.GET_REPORTS:
                return ADMIN;
            default:
                return null;
        }
    }

    private Object run(String op, UserDTO me, JsonObject data) throws DaoException {
        switch (op) {
            case Op.GET_PROFILE:          return common.getProfile(me);
            case Op.UPDATE_PROFILE:       return common.updateProfile(me, data);
            case Op.GET_COURSES:          return common.getCourses(data);
            case Op.GET_COURSE_DETAILS:   return common.getCourseDetails(data);
            case Op.REGISTER_COURSE:      return student.register(me, data);
            case Op.DROP_COURSE:          return student.drop(me, data);
            case Op.GET_MY_COURSES:       return student.getMyCourses(me);
            case Op.VIEW_GRADES:          return student.viewGrades(me);
            case Op.GET_ASSIGNED_COURSES: return instructor.getAssignedCourses(me);
            case Op.GET_COURSE_STUDENTS:  return instructor.getCourseStudents(me, data);
            case Op.UPDATE_GRADE:         return instructor.updateGrade(me, data);
            case Op.GET_USERS:            return admin.getUsers(data);
            case Op.CREATE_USER:          return admin.createUser(data);
            case Op.UPDATE_USER:          return admin.updateUser(data);
            case Op.DELETE_USER:          admin.deleteUser(me, data); return new JsonObject();
            case Op.ADD_COURSE:           return admin.addCourse(data);
            case Op.UPDATE_COURSE:        return admin.updateCourse(data);
            case Op.DELETE_COURSE:        admin.deleteCourse(data); return new JsonObject();
            case Op.ASSIGN_INSTRUCTOR:    return admin.assignInstructor(data);
            case Op.SET_CAPACITY:         return admin.setCapacity(data);
            case Op.GET_REPORTS:          return admin.getReports();
            default: throw new IllegalStateException("Unrouted operation " + op);
        }
    }
}
