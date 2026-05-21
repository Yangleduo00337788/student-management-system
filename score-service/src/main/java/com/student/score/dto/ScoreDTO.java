package com.student.score.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ScoreDTO {
    private Long id;
    private Long studentId;
    private Long courseId;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private Long selectionId;
    private Long teacherId;
    private String comment;
    private Integer status;
}
