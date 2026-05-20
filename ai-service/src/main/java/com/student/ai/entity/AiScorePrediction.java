package com.student.ai.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Table("ai_score_prediction")
public class AiScorePrediction {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long studentId;
    private Long courseId;
    private BigDecimal predictedScore;
    private String riskLevel;
    private String riskReason;
    private BigDecimal confidence;
    private String suggestion;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
