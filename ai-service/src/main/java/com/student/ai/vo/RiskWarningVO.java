package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "风险预警结果")
public class RiskWarningVO {
    @Schema(description = "总风险数")
    private int totalRisks;

    @Schema(description = "高风险数")
    private int highRiskCount;

    @Schema(description = "中风险数")
    private int mediumRiskCount;

    @Schema(description = "低风险数")
    private int lowRiskCount;

    @Schema(description = "风险详情列表")
    private List<RiskItem> riskItems;

    @Data
    public static class RiskItem {
        private Long studentId;
        private String studentName;
        private String className;
        private String riskType;
        private String riskLevel;
        private String description;
        private String suggestion;
    }
}
