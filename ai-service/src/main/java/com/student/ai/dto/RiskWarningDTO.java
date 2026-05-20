package com.student.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "风险预警请求")
public class RiskWarningDTO {

    @Schema(description = "学生ID(为空则检测全部)")
    private Long studentId;

    @Schema(description = "班级ID")
    private Long classId;
}
