package com.student.course.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.student.common.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("course_category")
public class CourseCategory extends BaseEntity {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String name;
    private Long parentId;
    private Integer sortOrder;
}
