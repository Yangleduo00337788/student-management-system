package com.student.ai.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.ai.entity.AiScorePrediction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface AiScorePredictionMapper extends BaseMapper<AiScorePrediction> {

    @Select("SELECT " +
            "su.real_name AS student_name, " +
            "ci.course_name, " +
            "COALESCE(AVG(si.total_score), 0) AS history_avg, " +
            "COALESCE((SELECT AVG(total_score) FROM score_info WHERE course_id = #{courseId} AND deleted = 0), 0) AS course_avg, " +
            "COALESCE((SELECT COUNT(*) * 100.0 / (SELECT COUNT(*) FROM course_selection cs2 WHERE cs2.student_id = #{studentId} AND cs2.status = 0) " +
            "FROM course_selection cs WHERE cs.student_id = #{studentId} AND cs.status = 0), 100) AS attendance_rate, " +
            "COALESCE((SELECT si2.usual_score FROM score_info si2 WHERE si2.student_id = #{studentId} AND si2.course_id = #{courseId} LIMIT 1), 0) AS usual_score " +
            "FROM score_info si " +
            "JOIN student_info st ON si.student_id = st.id " +
            "JOIN sys_user su ON st.user_id = su.id " +
            "JOIN course_info ci ON si.course_id = ci.id " +
            "WHERE si.student_id = #{studentId} AND si.course_id = #{courseId} AND si.deleted = 0 " +
            "GROUP BY su.real_name, ci.course_name")
    Map<String, Object> selectStudentPredictionData(Long studentId, Long courseId);
}
