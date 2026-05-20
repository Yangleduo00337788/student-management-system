package com.student.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "AI评语生成请求")
public class CommentDTO {

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID")
    private Long studentId;

    @NotBlank(message = "评语类型不能为空")
    @Schema(description = "评语类型: semester/usual/teacher")
    private String commentType;

    @Schema(description = "学期")
    private String semester;
}
