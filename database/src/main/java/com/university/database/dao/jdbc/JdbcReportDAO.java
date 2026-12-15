package com.university.database.dao.jdbc;

import com.university.common.model.CourseSummaryDTO;
import com.university.database.DaoException;
import com.university.database.dao.ReportDAO;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcReportDAO implements ReportDAO {

    @Override
    public Map<String, Integer> getTotals() throws DaoException {
        return Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT (SELECT COUNT(*) FROM Students) AS students, "
                    + "(SELECT COUNT(*) FROM Instructors) AS instructors, "
                    + "(SELECT COUNT(*) FROM Courses) AS courses, "
                    + "(SELECT COUNT(*) FROM Enrollments WHERE status = 'ENROLLED') AS enrollments");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                Map<String, Integer> totals = new LinkedHashMap<>();
                totals.put("students", rs.getInt("students"));
                totals.put("instructors", rs.getInt("instructors"));
                totals.put("courses", rs.getInt("courses"));
                totals.put("enrollments", rs.getInt("enrollments"));
                return totals;
            }
        });
    }

    @Override
    public List<CourseSummaryDTO> getCourseSummaries() throws DaoException {
        return Db.read(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT c.course_id, c.course_name, u.full_name AS instructor_name, c.capacity, "
                    + "(SELECT COUNT(*) FROM Enrollments e WHERE e.course_id = c.course_id AND e.status = 'ENROLLED') AS enrolled "
                    + "FROM Courses c "
                    + "LEFT JOIN Instructors i ON i.instructor_id = c.instructor_id "
                    + "LEFT JOIN Users u ON u.user_id = i.user_id "
                    + "ORDER BY c.course_name");
                 ResultSet rs = ps.executeQuery()) {
                List<CourseSummaryDTO> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new CourseSummaryDTO(
                            rs.getInt("course_id"),
                            rs.getString("course_name"),
                            rs.getString("instructor_name"),
                            rs.getInt("capacity"),
                            rs.getInt("enrolled")));
                }
                return list;
            }
        });
    }
}
