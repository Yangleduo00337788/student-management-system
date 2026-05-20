package com.student.ai.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Table("ai_chat_record")
public class AiChatRecord {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long userId;
    private String sessionId;
    private String role;
    private String content;
    private String messageType;
    private Integer tokens;
    private String modelName;
    private Integer deleted;
    private LocalDateTime createTime;
}
