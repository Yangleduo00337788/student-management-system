package com.student.user.dto;

import lombok.Data;

@Data
public class TeacherDTO {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String teacherNo;
    private String department;
    private String title;
    private String degree;
    private String email;
    private String phone;
    private Integer gender;
    private String specialty;
}
