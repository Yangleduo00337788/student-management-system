package com.student.course.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CourseVO {
    private Long id;
    private String courseName;
    private String courseCode;
    private Long teacherId;
    private String teacherName;
    private BigDecimal credit;
    private String semester;
    private Integer selectedCount;
    private Integer maxStudent;
    private Integer status;
    private String categoryName;
    private Integer totalHours;
    private Integer weekDay;
    private Integer startSection;
    private Integer endSection;
    private String classroom;
    private Integer examType;
    private String description;
    private LocalDateTime createTime;
}
