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
@Table("student_info")
public class StudentInfo extends BaseEntity {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long userId;
    private String studentNo;
    private Long classId;
    private String grade;
    private String major;
    private Integer enrollmentYear;
    private String idCard;
    private LocalDate birthDate;
    private String address;
    private String parentName;
    private String parentPhone;
}
