package com.student.course.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

@Data
@Table("course_selection")
public class CourseSelection {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long courseId;
    private Long studentId;
    private Integer status;
    private Integer deleted;
}
