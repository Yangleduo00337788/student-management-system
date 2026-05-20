package com.student.course.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.course.entity.CourseInfo;
import com.student.course.vo.CourseVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

@Mapper
public interface CourseInfoMapper extends BaseMapper<CourseInfo> {

    @Select("SELECT ci.*, su.real_name AS teacherName, cc.name AS categoryName " +
            "FROM course_info ci " +
            "LEFT JOIN sys_user su ON ci.teacher_id = su.id " +
            "LEFT JOIN course_category cc ON ci.category_id = cc.id " +
            "WHERE ci.id = #{id} AND ci.deleted = 0")
    CourseVO selectCourseVO(Long id);

    @SelectProvider(type = CourseVOProvider.class, method = "selectList")
    List<CourseVO> selectCourseVOList(String conditions);

    @SelectProvider(type = CourseVOProvider.class, method = "selectCount")
    long selectCourseVOCount(String conditions);

    class CourseVOProvider {
        public String selectList(String conditions) {
            return "SELECT ci.*, su.real_name AS teacherName, cc.name AS categoryName " +
                    "FROM course_info ci " +
                    "LEFT JOIN sys_user su ON ci.teacher_id = su.id " +
                    "LEFT JOIN course_category cc ON ci.category_id = cc.id " +
                    "WHERE ci.deleted = 0" + (conditions != null ? conditions : "");
        }

        public String selectCount(String conditions) {
            return "SELECT COUNT(*) FROM course_info ci WHERE ci.deleted = 0" +
                    (conditions != null ? conditions : "");
        }
    }
}
