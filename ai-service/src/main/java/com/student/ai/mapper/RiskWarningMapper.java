package com.student.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RiskWarningMapper {

    @Select("SELECT " +
            "si.id AS student_id, " +
            "su.real_name AS student_name, " +
            "ci.class_name, " +
            "COALESCE(AVG(sc.total_score), 0) AS avg_score, " +
            "COALESCE((SELECT COUNT(*) * 100.0 / NULLIF((SELECT COUNT(*) FROM course_selection cs2 WHERE cs2.student_id = si.id AND cs2.status = 0), 0) " +
            "FROM course_selection cs WHERE cs.student_id = si.id AND cs.status = 0), 100) AS attendance_rate, " +
            "0 AS absence_count " +
            "FROM student_info si " +
            "JOIN sys_user su ON si.user_id = su.id " +
            "LEFT JOIN class_info ci ON si.class_id = ci.id " +
            "LEFT JOIN score_info sc ON si.id = sc.student_id AND sc.deleted = 0 " +
            "WHERE si.deleted = 0 " +
            "GROUP BY si.id, su.real_name, ci.class_name " +
            "HAVING avg_score < 75 OR attendance_rate < 85")
    List<Map<String, Object>> selectAllRiskData();

    @Select("SELECT si.id AS student_id, su.real_name AS student_name, ci.class_name, " +
            "COALESCE(AVG(sc.total_score), 0) AS avg_score, " +
            "100 AS attendance_rate, 0 AS absence_count " +
            "FROM student_info si " +
            "JOIN sys_user su ON si.user_id = su.id " +
            "LEFT JOIN class_info ci ON si.class_id = ci.id " +
            "LEFT JOIN score_info sc ON si.id = sc.student_id AND sc.deleted = 0 " +
            "WHERE si.id = #{studentId} AND si.deleted = 0")
    List<Map<String, Object>> selectStudentRiskData(Long studentId);

    @Select("SELECT si.id AS student_id, su.real_name AS student_name, ci.class_name, " +
            "COALESCE(AVG(sc.total_score), 0) AS avg_score, " +
            "100 AS attendance_rate, 0 AS absence_count " +
            "FROM student_info si " +
            "JOIN sys_user su ON si.user_id = su.id " +
            "LEFT JOIN class_info ci ON si.class_id = ci.id " +
            "LEFT JOIN score_info sc ON si.id = sc.student_id AND sc.deleted = 0 " +
            "WHERE si.class_id = #{classId} AND si.deleted = 0 " +
            "GROUP BY si.id, su.real_name, ci.class_name " +
            "HAVING avg_score < 75")
    List<Map<String, Object>> selectClassRiskData(Long classId);
}
