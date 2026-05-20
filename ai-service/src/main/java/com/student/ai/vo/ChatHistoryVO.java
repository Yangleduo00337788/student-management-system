package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "聊天历史记录")
public class ChatHistoryVO {
    private Long id;
    private String sessionId;
    private String role;
    private String content;
    private String messageType;
    private LocalDateTime createTime;
}
