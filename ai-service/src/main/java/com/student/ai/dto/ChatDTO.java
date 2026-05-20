package com.student.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "AI聊天请求")
public class ChatDTO {

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "用户消息")
    private String message;

    @Schema(description = "会话ID(为空则创建新会话)")
    private String sessionId;
}
