package com.student.score.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.score.entity.ScoreInfo;
import com.student.score.vo.ScoreVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

@Mapper
public interface ScoreInfoMapper extends BaseMapper<ScoreInfo> {

    @Select("SELECT si.*, su.real_name AS studentName, ci.course_name AS courseName, " +
            "ROUND((IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5), 1) AS totalScore, " +
            "ROUND((IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5) / 10 - 5, 1) AS gradePoint, " +
            "CASE WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 90 THEN 'A' " +
            "WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 80 THEN 'B' " +
            "WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 70 THEN 'C' " +
            "WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 60 THEN 'D' ELSE 'F' END AS gradeLevel " +
            "FROM score_info si " +
            "LEFT JOIN student_info st ON si.student_id = st.id " +
            "LEFT JOIN sys_user su ON st.user_id = su.id " +
            "LEFT JOIN course_info ci ON si.course_id = ci.id " +
            "WHERE si.id = #{id} AND si.deleted = 0")
    ScoreVO selectScoreVO(Long id);

    @SelectProvider(type = ScoreVOProvider.class, method = "selectList")
    List<ScoreVO> selectScoreVOList(String conditions);

    @SelectProvider(type = ScoreVOProvider.class, method = "selectCount")
    long selectScoreVOCount(String conditions);

    class ScoreVOProvider {
        public String selectList(String conditions) {
            return "SELECT si.*, su.real_name AS studentName, ci.course_name AS courseName, " +
                    "ROUND((IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5), 1) AS totalScore, " +
                    "ROUND((IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5) / 10 - 5, 1) AS gradePoint, " +
                    "CASE WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 90 THEN 'A' " +
                    "WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 80 THEN 'B' " +
                    "WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 70 THEN 'C' " +
                    "WHEN IFNULL(si.usual_score,0) * 0.2 + IFNULL(si.midterm_score,0) * 0.3 + IFNULL(si.final_score,0) * 0.5 >= 60 THEN 'D' ELSE 'F' END AS gradeLevel " +
                    "FROM score_info si " +
                    "LEFT JOIN student_info st ON si.student_id = st.id " +
                    "LEFT JOIN sys_user su ON st.user_id = su.id " +
                    "LEFT JOIN course_info ci ON si.course_id = ci.id " +
                    "WHERE si.deleted = 0" + (conditions != null ? conditions : "");
        }

        public String selectCount(String conditions) {
            return "SELECT COUNT(*) FROM score_info si WHERE si.deleted = 0" +
                    (conditions != null ? conditions : "");
        }
    }
}
