package com.student.ai.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Table("ai_comment_record")
public class AiCommentRecord {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long studentId;
    private Long teacherId;
    private String commentType;
    private String aiComment;
    private String teacherComment;
    private Integer status;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
