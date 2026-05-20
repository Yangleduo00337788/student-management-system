package com.student.score.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Table("score_info")
public class ScoreInfo {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long selectionId;
    private Long courseId;
    private Long studentId;
    private Long teacherId;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeLevel;
    private Integer ranking;
    private String comment;
    private LocalDate examDate;
    private Integer status;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
