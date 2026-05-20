package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "AI聊天响应")
public class ChatVO {
    @Schema(description = "会话ID")
    private String sessionId;

    @Schema(description = "AI回复内容")
    private String message;

    @Schema(description = "角色: assistant")
    private String role;
}
