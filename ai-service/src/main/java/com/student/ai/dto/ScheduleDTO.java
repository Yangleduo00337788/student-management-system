package com.student.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "智能排课请求")
public class ScheduleDTO {
    @Schema(description = "年级")
    private String grade;

    @Schema(description = "学期")
    private String semester;
}
