package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "成绩预测结果")
public class PredictionVO {
    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "预测成绩")
    private BigDecimal predictedScore;

    @Schema(description = "风险等级: low/medium/high")
    private String riskLevel;

    @Schema(description = "风险原因")
    private String riskReason;

    @Schema(description = "置信度")
    private BigDecimal confidence;

    @Schema(description = "学习建议")
    private String suggestion;

    @Schema(description = "历史平均分")
    private BigDecimal historyAvg;

    @Schema(description = "出勤率")
    private BigDecimal attendanceRate;
}
