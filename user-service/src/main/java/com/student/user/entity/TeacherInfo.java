package com.student.user.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.student.common.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("teacher_info")
public class TeacherInfo extends BaseEntity {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long userId;
    private String teacherNo;
    private String department;
    private String title;
    private String degree;
    private String specialty;
    private LocalDate entryDate;
}
