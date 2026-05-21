package com.student.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "智能排课建议")
public class ScheduleVO {
    @Schema(description = "排课建议文本")
    private String advice;

    @Schema(description = "课程安排列表")
    private List<ScheduleItem> items;

    @Data
    public static class ScheduleItem {
        private String courseName;
        private String teacherName;
        private String suggestedTime;
        private String suggestedClassroom;
        private String reason;
    }
}
