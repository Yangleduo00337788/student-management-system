package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "AI评语结果")
public class CommentVO {
    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "评语类型")
    private String commentType;

    @Schema(description = "AI生成的评语")
    private String aiComment;

    @Schema(description = "总评成绩")
    private String totalScore;

    @Schema(description = "表现总结")
    private String performance;
}
