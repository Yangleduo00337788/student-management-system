package com.student.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ProfileUpdateDTO {
    private String realName;
    private String email;
    private String phone;
    private Integer gender;
    private String avatar;
}
