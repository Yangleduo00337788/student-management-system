package com.student.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface LearningAnalysisMapper {

    @Select("SELECT " +
            "su.real_name AS studentName, " +
            "ci.class_name AS className, " +
            "ci.grade, " +
            "COALESCE(AVG(sc.total_score), 0) AS avgScore, " +
            "COALESCE(SUM(sc.total_score), 0) AS totalScore, " +
            "COUNT(sc.id) AS courseCount, " +
            "COALESCE((SELECT COUNT(*) * 100.0 / NULLIF((SELECT COUNT(*) FROM course_selection cs2 WHERE cs2.student_id = si.id AND cs2.status = 0), 0) " +
            "FROM course_selection cs WHERE cs.student_id = si.id AND cs.status = 0), 100) AS attendanceRate " +
            "FROM student_info si " +
            "JOIN sys_user su ON si.user_id = su.id " +
            "LEFT JOIN class_info ci ON si.class_id = ci.id " +
            "LEFT JOIN score_info sc ON si.id = sc.student_id AND sc.deleted = 0 " +
            "WHERE si.id = #{studentId} AND si.deleted = 0 " +
            "GROUP BY su.real_name, ci.class_name, ci.grade")
    Map<String, Object> selectStudentOverview(Long studentId);

    @Select("SELECT " +
            "ci.course_name AS courseName, " +
            "sc.usual_score AS usualScore, " +
            "sc.midterm_score AS midtermScore, " +
            "sc.final_score AS finalScore, " +
            "sc.total_score AS totalScore, " +
            "sc.grade_point AS gradePoint, " +
            "sc.grade_level AS gradeLevel " +
            "FROM score_info sc " +
            "JOIN course_info ci ON sc.course_id = ci.id " +
            "WHERE sc.student_id = (SELECT id FROM student_info WHERE id = #{studentId}) AND sc.deleted = 0 " +
            "ORDER BY sc.total_score DESC")
    List<Map<String, Object>> selectStudentCourses(Long studentId);
}
