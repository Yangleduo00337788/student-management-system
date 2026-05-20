package com.student.classinfo.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.classinfo.entity.ClassInfo;
import com.student.classinfo.vo.ClassVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

@Mapper
public interface ClassInfoMapper extends BaseMapper<ClassInfo> {

    @Select("SELECT ci.*, su.real_name AS headTeacherName " +
            "FROM class_info ci " +
            "LEFT JOIN sys_user su ON ci.head_teacher_id = su.id " +
            "WHERE ci.id = #{id} AND ci.deleted = 0")
    ClassVO selectClassVO(Long id);

    @SelectProvider(type = ClassVOProvider.class, method = "selectList")
    List<ClassVO> selectClassVOList(String conditions);

    @SelectProvider(type = ClassVOProvider.class, method = "selectCount")
    long selectClassVOCount(String conditions);

    class ClassVOProvider {
        public String selectList(String conditions) {
            return "SELECT ci.*, su.real_name AS headTeacherName " +
                    "FROM class_info ci " +
                    "LEFT JOIN sys_user su ON ci.head_teacher_id = su.id " +
                    "WHERE ci.deleted = 0" + (conditions != null ? conditions : "");
        }

        public String selectCount(String conditions) {
            return "SELECT COUNT(*) FROM class_info ci WHERE ci.deleted = 0" +
                    (conditions != null ? conditions : "");
        }
    }
}
