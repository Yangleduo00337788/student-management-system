package com.student.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "学生信息VO")
public class StudentVO {
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String studentNo;
    private Long classId;
    private String className;
    private String grade;
    private String major;
    private Integer enrollmentYear;
    private String email;
    private String phone;
    private Integer gender;
    private String avatar;
    private Integer status;
    private LocalDate birthDate;
    private String idCard;
    private String address;
    private String parentName;
    private String parentPhone;
    private LocalDateTime createTime;
}
