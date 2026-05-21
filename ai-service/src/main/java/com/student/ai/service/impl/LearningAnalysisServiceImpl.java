package com.student.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.ai.dto.AnalysisDTO;
import com.student.ai.mapper.LearningAnalysisMapper;
import com.student.ai.mapper.SysConfigMapper;
import com.student.ai.service.LearningAnalysisService;
import com.student.ai.vo.AnalysisVO;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningAnalysisServiceImpl implements LearningAnalysisService {

    private final ChatLanguageModel chatModel;
    private final LearningAnalysisMapper analysisMapper;
    private final SysConfigMapper sysConfigMapper;

    private ChatLanguageModel cachedModel;
    private long lastModelRefresh = 0;

    private ChatLanguageModel getDynamicModel() {
        long now = System.currentTimeMillis();
        if (cachedModel != null && now - lastModelRefresh < 300_000) return cachedModel;
        try {
            String apiKeyDef = sysConfigMapper.selectAiApiKey();
            String apiKey = apiKeyDef != null ? apiKeyDef.trim() : "";
            String modelNameDef = sysConfigMapper.selectAiModel();
            String modelName = modelNameDef != null ? modelNameDef.trim() : "deepseek-chat";
            String baseUrlDef = sysConfigMapper.selectAiApiUrl();
            String baseUrl = baseUrlDef != null ? baseUrlDef.trim() : "https://api.deepseek.com";
            if (StrUtil.isNotBlank(apiKey) && apiKey.length() >= 8) {
                cachedModel = OpenAiChatModel.builder().apiKey(apiKey).baseUrl(baseUrl)
                        .modelName(modelName).temperature(0.5).maxTokens(4096)
                        .timeout(Duration.ofSeconds(60)).build();
                lastModelRefresh = now;
                return cachedModel;
            }
        } catch (Exception e) {
            log.warn("LearningAnalysis 读取 sys_config 失败", e);
        }
        return chatModel;
    }

    @Override
    public AnalysisVO analyze(AnalysisDTO dto) {
        Map<String, Object> overview = analysisMapper.selectStudentOverview(dto.getStudentId());
        if (overview == null || overview.isEmpty()) {
            AnalysisVO vo = new AnalysisVO();
            vo.setStudentId(dto.getStudentId());
            vo.setAnalysis("暂无该学生的成绩数据，请先录入成绩。");
            return vo;
        }

        List<Map<String, Object>> courses = analysisMapper.selectStudentCourses(dto.getStudentId());

        StringBuilder sb = new StringBuilder();
        sb.append("学生概况：\n");
        sb.append("姓名：").append(overview.getOrDefault("studentName", "")).append("\n");
        sb.append("班级：").append(overview.getOrDefault("className", "")).append("\n");
        sb.append("年级：").append(overview.getOrDefault("grade", "")).append("\n");
        sb.append("总评平均分：").append(overview.getOrDefault("avgScore", "0")).append("\n");
        sb.append("总成绩：").append(overview.getOrDefault("totalScore", "0")).append("\n");
        sb.append("课程数：").append(overview.getOrDefault("courseCount", "0")).append("\n");
        sb.append("出勤率：").append(overview.getOrDefault("attendanceRate", "100")).append("%\n\n");
        sb.append("各科成绩：\n");
        for (Map<String, Object> c : courses) {
            sb.append("- ").append(c.getOrDefault("courseName", ""));
            sb.append(" 平时:").append(c.getOrDefault("usualScore", "N/A"));
            sb.append(" 期中:").append(c.getOrDefault("midtermScore", "N/A"));
            sb.append(" 期末:").append(c.getOrDefault("finalScore", "N/A"));
            sb.append(" 总评:").append(c.getOrDefault("totalScore", "N/A"));
            sb.append(" 绩点:").append(c.getOrDefault("gradePoint", "N/A"));
            sb.append(" 等级:").append(c.getOrDefault("gradeLevel", "N/A"));
            sb.append("\n");
        }

        String prompt = sb.toString();

        String aiResponse;
        try {
            AiMessage response = getDynamicModel().generate(
                    java.util.List.of(
                            new SystemMessage("你是一个教育学习分析师，擅长根据学生成绩数据给出全面的学习分析。请严格按以下格式返回：\n\n综合评语: XXX\n优势分析: XXX\n薄弱环节: XXX\n学习建议: XXX"),
                            new UserMessage(prompt)
                    )
            ).content();
            aiResponse = response.text();
            log.info("LearningAnalysis response: [{}]", aiResponse);
        } catch (Exception e) {
            log.error("LearningAnalysis AI 分析失败", e);
            aiResponse = "综合评语: 数据不足，无法生成详细分析。\n优势分析: 暂无数据\n薄弱环节: 暂无数据\n学习建议: 建议先录入成绩数据。";
        }

        AnalysisVO vo = new AnalysisVO();
        vo.setStudentId(dto.getStudentId());
        vo.setStudentName((String) overview.getOrDefault("studentName", ""));
        vo.setClassName((String) overview.getOrDefault("className", ""));
        vo.setAvgScore(toBigDecimal(overview.get("avgScore")));
        vo.setCourseCount(toInt(overview.get("courseCount")));
        vo.setAttendanceRate(toBigDecimal(overview.get("attendanceRate")));
        vo.setAnalysis(extractContent(aiResponse, "综合评语"));
        vo.setStrengths(extractContent(aiResponse, "优势分析"));
        vo.setWeaknesses(extractContent(aiResponse, "薄弱环节"));
        vo.setSuggestion(extractContent(aiResponse, "学习建议"));
        return vo;
    }

    private String extractContent(String text, String key) {
        Matcher m = Pattern.compile(key + "[：:]*\\s*(.+)").matcher(text);
        if (m.find()) {
            String val = m.group(1).trim();
            return val.replaceAll("[\r\n]+.*", "").trim();
        }
        for (String line : text.split("\n")) {
            if (line.contains(key)) return line.replaceFirst(".*[:：]", "").trim();
        }
        return "";
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        try { return new BigDecimal(val.toString()); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private int toInt(Object val) {
        if (val == null) return 0;
        if (val instanceof Integer i) return i;
        if (val instanceof Long l) return l.intValue();
        if (val instanceof BigDecimal bd) return bd.intValue();
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return 0; }
    }
}
