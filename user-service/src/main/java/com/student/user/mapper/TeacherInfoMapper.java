package com.student.user.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.user.entity.TeacherInfo;
import com.student.user.vo.TeacherVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

@Mapper
public interface TeacherInfoMapper extends BaseMapper<TeacherInfo> {

    @Select("SELECT ti.*, su.username, su.real_name, su.email, su.phone, su.gender, su.avatar, su.status " +
            "FROM teacher_info ti " +
            "LEFT JOIN sys_user su ON ti.user_id = su.id " +
            "WHERE ti.id = #{id} AND ti.deleted = 0")
    TeacherVO selectTeacherVO(Long id);

    @SelectProvider(type = TeacherVOProvider.class, method = "buildQuery")
    List<TeacherVO> selectTeacherVOList(String conditions);

    @SelectProvider(type = TeacherVOProvider.class, method = "buildCount")
    long selectTeacherVOCount(String conditions);

    class TeacherVOProvider {
        public String buildQuery(String conditions) {
            return "SELECT ti.*, su.username, su.real_name, su.email, su.phone, su.gender, su.avatar, su.status " +
                    "FROM teacher_info ti " +
                    "LEFT JOIN sys_user su ON ti.user_id = su.id " +
                    "WHERE ti.deleted = 0" + (conditions != null ? conditions : "");
        }
        public String buildCount(String conditions) {
            return "SELECT COUNT(*) FROM teacher_info ti " +
                    "LEFT JOIN sys_user su ON ti.user_id = su.id " +
                    "WHERE ti.deleted = 0" + (conditions != null ? conditions : "");
        }
    }
}
