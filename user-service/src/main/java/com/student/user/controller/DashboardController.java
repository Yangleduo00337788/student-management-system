package com.student.user.controller;

import com.student.common.core.base.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "工作台统计")
@RestController
@RequestMapping("/user/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final JdbcTemplate jdbcTemplate;

    @Operation(summary = "获取首页统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();

        Long studentCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM student_info WHERE deleted = 0", Long.class);
        Long teacherCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM teacher_info WHERE deleted = 0", Long.class);
        Long courseCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM course_info WHERE deleted = 0", Long.class);
        Long classCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM class_info WHERE deleted = 0", Long.class);
        Long todayLogins = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_oper_log WHERE operation LIKE '%登录%' AND DATE(create_time) = CURDATE()", Long.class);
        Long activeTeachers = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT teacher_id) FROM score_info WHERE deleted = 0 AND DATE(create_time) = CURDATE()", Long.class);
        Long onlineStudents = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT sol.user_id) FROM sys_oper_log sol " +
                "JOIN sys_user su ON sol.user_id = su.id " +
                "WHERE su.user_type = 1 AND su.deleted = 0 AND DATE(sol.create_time) = CURDATE()", Long.class);

        stats.put("studentCount", studentCount);
        stats.put("teacherCount", teacherCount);
        stats.put("courseCount", courseCount);
        stats.put("classCount", classCount);
        stats.put("todayLogins", todayLogins);
        stats.put("activeTeachers", activeTeachers);
        stats.put("onlineStudents", onlineStudents);

        return Result.success(stats);
    }

    @Operation(summary = "获取最近动态")
    @GetMapping("/activities")
    public Result<List<Map<String, Object>>> activities() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.addAll(jdbcTemplate.queryForList(
                "SELECT CONCAT('新增学生: ', su.real_name) AS content, si.create_time AS time, 'success' AS type " +
                "FROM student_info si JOIN sys_user su ON si.user_id = su.id " +
                "WHERE si.deleted = 0 ORDER BY si.create_time DESC LIMIT 5"));
        list.addAll(jdbcTemplate.queryForList(
                "SELECT CONCAT('成绩录入: ', ci.course_name, ' - ', su.real_name) AS content, si.create_time AS time, 'info' AS type " +
                "FROM score_info si JOIN course_info ci ON si.course_id = ci.id " +
                "JOIN student_info st ON si.student_id = st.id JOIN sys_user su ON st.user_id = su.id " +
                "WHERE si.deleted = 0 ORDER BY si.create_time DESC LIMIT 5"));
        list.addAll(jdbcTemplate.queryForList(
                "SELECT CONCAT('系统消息: ', title) AS content, create_time AS time, 'warning' AS type " +
                "FROM sys_message WHERE deleted = 0 ORDER BY create_time DESC LIMIT 5"));
        list.sort((a, b) -> {
            String ta = a.get("time") != null ? a.get("time").toString() : "";
            String tb = b.get("time") != null ? b.get("time").toString() : "";
            return tb.compareTo(ta);
        });
        if (list.size() > 10) list.subList(0, 10);
        return Result.success(list);
    }

    @Operation(summary = "获取数据大屏统计")
    @GetMapping("/screen")
    public Result<Map<String, Object>> screen() {
        Map<String, Object> data = new HashMap<>();

        Long studentCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM student_info WHERE deleted = 0", Long.class);
        Long teacherCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM teacher_info WHERE deleted = 0", Long.class);
        Long courseCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM course_info WHERE deleted = 0", Long.class);
        Long totalScores = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM score_info WHERE deleted = 0", Long.class);
        Long passedCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM score_info WHERE deleted = 0 AND total_score >= 60", Long.class);

        data.put("studentCount", studentCount);
        data.put("teacherCount", teacherCount);
        data.put("courseCount", courseCount);
        data.put("totalScores", totalScores);
        data.put("passRate", totalScores > 0 ? Math.round(passedCount * 10000.0 / totalScores) / 100.0 : 0);

        data.put("scoreDistribution", jdbcTemplate.queryForList(
                "SELECT CASE WHEN total_score >= 90 THEN '优秀' WHEN total_score >= 80 THEN '良好' " +
                "WHEN total_score >= 70 THEN '中等' WHEN total_score >= 60 THEN '及格' ELSE '不及格' END AS name, " +
                "COUNT(*) AS value FROM score_info WHERE deleted = 0 AND total_score IS NOT NULL " +
                "GROUP BY name ORDER BY FIELD(name,'优秀','良好','中等','及格','不及格')"));

        data.put("courseDistribution", jdbcTemplate.queryForList(
                "SELECT ci.course_name AS name, COUNT(*) AS value FROM score_info si " +
                "JOIN course_info ci ON si.course_id = ci.id " +
                "WHERE si.deleted = 0 GROUP BY ci.course_name ORDER BY value DESC LIMIT 10"));

        List<String> trendMonths = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate m = now.minusMonths(i);
            trendMonths.add(m.getMonthValue() + "月");
        }
        data.put("trendMonths", trendMonths);
        List<Map<String, Object>> avgScores = jdbcTemplate.queryForList(
                "SELECT DATE_FORMAT(create_time, '%Y-%m') AS month_key, ROUND(AVG(total_score), 1) AS avg_score FROM score_info " +
                "WHERE deleted = 0 AND total_score IS NOT NULL AND create_time >= DATE_SUB(NOW(), INTERVAL 6 MONTH) " +
                "GROUP BY month_key ORDER BY month_key");
        for (Map<String, Object> row : avgScores) {
            String mk = (String) row.remove("month_key");
            if (mk != null) row.put("month", Integer.parseInt(mk.substring(5)) + "月");
        }
        data.put("avgScores", avgScores);

        return Result.success(data);
    }
}
