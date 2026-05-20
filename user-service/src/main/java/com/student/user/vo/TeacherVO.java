package com.student.user.vo;

import lombok.Data;

@Data
public class TeacherVO {
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String teacherNo;
    private String department;
    private String title;
    private String degree;
    private String specialty;
    private String email;
    private String phone;
    private Integer gender;
    private String avatar;
    private Integer status;
}
