package com.student.course.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CourseDTO {
    private Long id;
    private String courseName;
    private String courseCode;
    private Long categoryId;
    private Long teacherId;
    private String teacherName;
    private BigDecimal credit;
    private String semester;
    private Integer maxStudent;
    private Integer status;
    private Integer totalHours;
    private Integer weekDay;
    private Integer startSection;
    private Integer endSection;
    private String classroom;
    private Integer examType;
    private String description;
}
