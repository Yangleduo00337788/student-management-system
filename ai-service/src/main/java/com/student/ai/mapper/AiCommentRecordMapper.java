package com.student.ai.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.ai.entity.AiCommentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface AiCommentRecordMapper extends BaseMapper<AiCommentRecord> {

    @Select("SELECT " +
            "su.real_name AS student_name, " +
            "ci.grade, " +
            "ci.class_name, " +
            "COALESCE((SELECT SUM(si.total_score) FROM score_info si WHERE si.student_id = #{studentId} AND si.deleted = 0), 0) AS total_score, " +
            "COALESCE((SELECT COUNT(*) FROM score_info si2 WHERE si2.student_id = #{studentId} AND si2.deleted = 0), 0) AS course_count, " +
            "COALESCE((SELECT AVG(si3.total_score) FROM score_info si3 WHERE si3.student_id = #{studentId} AND si3.deleted = 0), 0) AS avg_score " +
            "FROM student_info si " +
            "JOIN sys_user su ON si.user_id = su.id " +
            "LEFT JOIN class_info ci ON si.class_id = ci.id " +
            "WHERE si.id = #{studentId} AND si.deleted = 0")
    Map<String, Object> selectStudentCommentData(Long studentId);
}
