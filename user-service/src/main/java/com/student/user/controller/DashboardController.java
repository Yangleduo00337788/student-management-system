package com.student.user.controller;

import com.student.common.core.base.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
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

        stats.put("studentCount", studentCount);
        stats.put("teacherCount", teacherCount);
        stats.put("courseCount", courseCount);
        stats.put("classCount", classCount);
        stats.put("todayLogins", 0);
        stats.put("activeTeachers", 0);
        stats.put("onlineStudents", 0);

        return Result.success(stats);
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

        data.put("trendMonths", java.util.List.of("1月", "2月", "3月", "4月", "5月", "6月"));
        data.put("avgScores", jdbcTemplate.queryForList(
                "SELECT MONTH(create_time) AS m, ROUND(AVG(total_score), 1) AS avg_score FROM score_info " +
                "WHERE deleted = 0 AND total_score IS NOT NULL AND create_time >= DATE_SUB(NOW(), INTERVAL 6 MONTH) " +
                "GROUP BY MONTH(create_time) ORDER BY m"));

        return Result.success(data);
    }
}
