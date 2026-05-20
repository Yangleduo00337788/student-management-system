package com.student.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "消息VO")
public class MessageVO {
    private Long id;
    private String title;
    private String content;
    private String messageType;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}
