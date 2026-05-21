package com.student.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "学习分析请求")
public class AnalysisDTO {
    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID")
    private Long studentId;
}
