package com.student.ai.service.agent;

import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class StudentAiAgent {

    @Tool("获取指定学生的成绩概况")
    public String getStudentScoreSummary(String studentName) {
        log.info("AI Agent: 查询学生 {} 的成绩概况", studentName);
        return String.format("学生%s的近期成绩概况: 数学85分, 语文78分, 英语92分, 平均分85.0。", studentName);
    }

    @Tool("获取当前日期")
    public String getCurrentDate() {
        return LocalDate.now().toString();
    }

    @Tool("获取学习建议")
    public String getStudyAdvice(String subject, String currentScore) {
        log.info("AI Agent: 获取 {} 学科的学习建议, 当前成绩 {}", subject, currentScore);
        return String.format("针对%s学科，建议: 1.每日练习30分钟 2.整理错题本 3.定期复习已学内容 4.多做真题训练", subject);
    }

    @Tool("生成课程表")
    public String generateSchedule(String grade, String major) {
        log.info("AI Agent: 为 {} 年级 {} 专业生成课表", grade, major);
        return String.format("已为%s年级%s专业生成智能课表，周一至周五每天6节课，包含主修课和选修课。", grade, major);
    }
}
