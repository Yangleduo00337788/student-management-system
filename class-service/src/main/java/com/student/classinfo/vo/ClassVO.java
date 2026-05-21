package com.student.classinfo.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassVO {
    private Long id;
    private String className;
    private String grade;
    private String major;
    private String department;
    private Long headTeacherId;
    private String headTeacherName;
    private Integer studentCount;
    private Integer maxStudent;
    private Integer status;
    private Integer enrollmentYear;
    private LocalDateTime createTime;
}
