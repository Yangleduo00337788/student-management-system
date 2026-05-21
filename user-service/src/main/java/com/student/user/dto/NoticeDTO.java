package com.student.user.dto;

import lombok.Data;

@Data
public class NoticeDTO {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer priority;
    private Long publisherId;
    private Integer status;
    private String targetType;
}
