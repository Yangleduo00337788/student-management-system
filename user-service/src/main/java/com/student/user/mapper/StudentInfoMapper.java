package com.student.user.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.user.entity.StudentInfo;
import com.student.user.vo.StudentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

@Mapper
public interface StudentInfoMapper extends BaseMapper<StudentInfo> {

    @Select("SELECT si.*, su.username, su.real_name, su.email, su.phone, su.gender, su.avatar, su.status, " +
            "ci.class_name FROM student_info si " +
            "LEFT JOIN sys_user su ON si.user_id = su.id " +
            "LEFT JOIN class_info ci ON si.class_id = ci.id " +
            "WHERE si.id = #{id} AND si.deleted = 0")
    StudentVO selectStudentVO(Long id);

    @SelectProvider(type = StudentVOProvider.class, method = "buildQuery")
    List<StudentVO> selectStudentVOList(String conditions);

    @SelectProvider(type = StudentVOProvider.class, method = "buildCount")
    long selectStudentVOCount(String conditions);

    class StudentVOProvider {
        public String buildQuery(String conditions) {
            return "SELECT si.*, su.username, su.real_name, su.email, su.phone, su.gender, su.avatar, su.status, " +
                    "ci.class_name FROM student_info si " +
                    "LEFT JOIN sys_user su ON si.user_id = su.id " +
                    "LEFT JOIN class_info ci ON si.class_id = ci.id " +
                    "WHERE si.deleted = 0 " + (conditions != null ? conditions : "");
        }
        public String buildCount(String conditions) {
            return "SELECT COUNT(*) FROM student_info si " +
                    "LEFT JOIN sys_user su ON si.user_id = su.id " +
                    "WHERE si.deleted = 0 " + (conditions != null ? conditions : "");
        }
    }
}
