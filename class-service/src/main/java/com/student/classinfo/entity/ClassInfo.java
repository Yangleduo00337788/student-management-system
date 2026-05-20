package com.student.classinfo.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Table("class_info")
public class ClassInfo {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String className;
    private String grade;
    private String major;
    private String department;
    private Long headTeacherId;
    private Long monitorId;
    private Integer studentCount;
    private Integer maxStudent;
    private Integer status;
    private Integer enrollmentYear;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
