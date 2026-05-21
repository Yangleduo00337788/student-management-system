package com.student.user.dto;

import lombok.Data;

@Data
public class OperLogDTO {
    private String module;
    private String operation;
    private String username;
    private Integer status;
}
