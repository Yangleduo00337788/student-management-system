package com.student.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ScheduleAdviceMapper {

    @Select("SELECT ci.course_name AS courseName, " +
            "ci.credit, " +
            "ci.total_hours AS totalHours, " +
            "ci.semester, " +
            "ci.week_day AS weekDay, " +
            "ci.start_section AS startSection, " +
            "ci.end_section AS endSection, " +
            "ci.classroom, " +
            "su.real_name AS teacherName " +
            "FROM course_info ci " +
            "LEFT JOIN teacher_info ti ON ci.teacher_id = ti.id " +
            "LEFT JOIN sys_user su ON ti.user_id = su.id " +
            "WHERE ci.deleted = 0 " +
            "ORDER BY ci.credit DESC")
    List<Map<String, Object>> selectAllCourses();

    @Select("SELECT DISTINCT grade FROM class_info WHERE deleted = 0 ORDER BY grade")
    List<String> selectAllGrades();
}
