package com.student.classinfo.dto;

import lombok.Data;

@Data
public class ClassDTO {
    private Long id;
    private String className;
    private String grade;
    private String major;
    private String department;
    private Long headTeacherId;
    private String headTeacherName;
    private Integer maxStudent;
    private Integer status;
    private Integer enrollmentYear;
}
