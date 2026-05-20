package com.student.course.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Table("course_info")
public class CourseInfo {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String courseName;
    private String courseCode;
    private Long categoryId;
    private Long teacherId;
    private BigDecimal credit;
    private Integer totalHours;
    private Integer maxStudent;
    private Integer selectedCount;
    private String semester;
    private Integer weekDay;
    private Integer startSection;
    private Integer endSection;
    private String classroom;
    private Integer status;
    private Integer examType;
    private String description;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
