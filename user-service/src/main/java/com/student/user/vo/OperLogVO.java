package com.student.user.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperLogVO {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String operation;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseData;
    private String ip;
    private Long duration;
    private Integer status;
    private String errorMsg;
    private LocalDateTime createTime;
}
