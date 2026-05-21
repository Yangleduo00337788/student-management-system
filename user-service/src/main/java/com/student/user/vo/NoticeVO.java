package com.student.user.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NoticeVO {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer priority;
    private Long publisherId;
    private String publisherName;
    private Integer status;
    private String targetType;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
