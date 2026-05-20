package com.student.score.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScoreVO {
    private Long id;
    private Long studentId;
    private Long courseId;
    private String studentName;
    private String courseName;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeLevel;
    private Integer ranking;
    private String comment;
    private Integer status;
    private LocalDateTime createTime;
}
