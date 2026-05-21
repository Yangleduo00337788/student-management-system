package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "学习分析结果")
public class AnalysisVO {
    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "班级")
    private String className;

    @Schema(description = "总评平均分")
    private BigDecimal avgScore;

    @Schema(description = "课程数")
    private int courseCount;

    @Schema(description = "出勤率")
    private BigDecimal attendanceRate;

    @Schema(description = "AI 综合评语")
    private String analysis;

    @Schema(description = "优势分析")
    private String strengths;

    @Schema(description = "薄弱环节")
    private String weaknesses;

    @Schema(description = "学习建议")
    private String suggestion;
}
