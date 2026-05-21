package com.student.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.ai.dto.ScorePredictionDTO;
import com.student.ai.entity.AiScorePrediction;
import com.student.ai.mapper.AiScorePredictionMapper;
import com.student.ai.mapper.SysConfigMapper;
import com.student.ai.service.ScorePredictionService;
import com.student.ai.vo.PredictionVO;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScorePredictionServiceImpl implements ScorePredictionService {

    private final ChatLanguageModel chatModel;
    private final AiScorePredictionMapper predictionMapper;
    private final SysConfigMapper sysConfigMapper;

    private ChatLanguageModel cachedModel;
    private long lastModelRefresh = 0;

    private ChatLanguageModel getDynamicModel() {
        long now = System.currentTimeMillis();
        if (cachedModel != null && now - lastModelRefresh < 300_000) {
            return cachedModel;
        }
        try {
            String apiKeyDef = sysConfigMapper.selectAiApiKey();
            String apiKey = apiKeyDef != null ? apiKeyDef.trim() : "";
            String modelNameDef = sysConfigMapper.selectAiModel();
            String modelName = modelNameDef != null ? modelNameDef.trim() : "deepseek-chat";
            String baseUrlDef = sysConfigMapper.selectAiApiUrl();
            String baseUrl = baseUrlDef != null ? baseUrlDef.trim() : "https://api.deepseek.com";
            log.info("ScorePrediction 动态模型: apiKey len={} baseUrl={} model={}",
                    apiKey.length(), baseUrl, modelName);
            if (StrUtil.isNotBlank(apiKey) && apiKey.length() >= 8) {
                cachedModel = OpenAiChatModel.builder()
                        .apiKey(apiKey)
                        .baseUrl(baseUrl)
                        .modelName(modelName)
                        .temperature(0.7)
                        .maxTokens(4096)
                        .timeout(Duration.ofSeconds(60))
                        .build();
                lastModelRefresh = now;
                return cachedModel;
            }
        } catch (Exception e) {
            log.warn("ScorePrediction 读取 sys_config 失败，回退默认模型", e);
        }
        return chatModel;
    }

    @Override
    public PredictionVO predict(ScorePredictionDTO dto) {
        Map<String, Object> studentData = predictionMapper.selectStudentPredictionData(dto.getStudentId(), dto.getCourseId());
        if (studentData == null) {
            PredictionVO fallback = new PredictionVO();
            fallback.setStudentId(dto.getStudentId());
            fallback.setRiskLevel("low");
            fallback.setConfidence(BigDecimal.valueOf(50));
            fallback.setPredictedScore(BigDecimal.valueOf(75));
            fallback.setSuggestion("暂无学生数据，建议先录入成绩后再进行预测。");
            fallback.setRiskReason("无历史成绩数据");
            return fallback;
        }

        String prompt = String.format("""
                基于以下学生数据，预测该学生的期末成绩和挂科风险：
                
                学生信息：%s
                历史平均分：%s
                课程平均分：%s
                出勤率：%s
                平时成绩：%s
                
                请按以下格式返回：
                预测成绩: XX
                风险等级: high/medium/low
                风险原因: XX
                学习建议: XX
                """,
                studentData.getOrDefault("studentName", ""),
                studentData.getOrDefault("historyAvg", "N/A"),
                studentData.getOrDefault("courseAvg", "N/A"),
                studentData.getOrDefault("attendanceRate", "N/A"),
                studentData.getOrDefault("usualScore", "N/A")
        );

        String aiResponse;
        try {
            AiMessage response = getDynamicModel().generate(
                    java.util.List.of(
                            new SystemMessage("你是一个教育数据分析专家，擅长预测学生成绩和评估学习风险。请基于数据给出专业预测。必须严格按照以下格式返回，不要添加额外内容：\n\n预测成绩: （数字）\n风险等级: high/medium/low\n风险原因: （原因说明）\n学习建议: （具体建议）"),
                            new UserMessage(prompt)
                    )
            ).content();
            aiResponse = response.text();
            log.info("AI prediction raw response: [{}]", aiResponse);
        } catch (Exception e) {
            log.error("AI prediction failed", e);
            aiResponse = "预测成绩: 75\n风险等级: low\n风险原因: 数据不足，基于历史平均估算\n学习建议: 保持当前学习状态，建议加强课后复习。";
        }

        BigDecimal predictedScore = extractScore(aiResponse, studentData);
        String riskLevel = extractRiskLevel(aiResponse);
        String riskReason = extractContent(aiResponse, "风险原因");
        String suggestion = extractContent(aiResponse, "学习建议");
        if (StrUtil.isBlank(suggestion)) {
            suggestion = "建议根据学生学习情况制定个性化辅导方案，加强薄弱环节训练。";
        }

        AiScorePrediction pred = new AiScorePrediction();
        pred.setStudentId(dto.getStudentId());
        pred.setCourseId(dto.getCourseId());
        pred.setPredictedScore(predictedScore);
        pred.setRiskLevel(riskLevel);
        pred.setRiskReason(riskReason);
        pred.setConfidence(BigDecimal.valueOf(85));
        pred.setSuggestion(suggestion);
        predictionMapper.insert(pred);

        PredictionVO vo = new PredictionVO();
        vo.setStudentId(dto.getStudentId());
        vo.setStudentName((String) studentData.getOrDefault("studentName", ""));
        vo.setCourseId(dto.getCourseId());
        vo.setCourseName((String) studentData.getOrDefault("courseName", ""));
        vo.setPredictedScore(predictedScore);
        vo.setRiskLevel(riskLevel);
        vo.setRiskReason(riskReason);
        vo.setConfidence(BigDecimal.valueOf(85));
        vo.setSuggestion(suggestion);
        vo.setHistoryAvg(toBigDecimal(studentData.get("historyAvg")));
        vo.setAttendanceRate(toBigDecimal(studentData.get("attendanceRate")));
        return vo;
    }

    private BigDecimal extractScore(String text, Map<String, Object> data) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("预测成绩[：:]*\\s*(\\d+(\\.\\d+)?)").matcher(text);
        if (m.find()) {
            try { return new BigDecimal(m.group(1)); } catch (Exception ignored) {}
        }
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("(\\d+(\\.\\d+)?)").matcher(text);
        if (m2.find()) {
            try { return new BigDecimal(m2.group(1)); } catch (Exception ignored) {}
        }
        Object avg = data.get("historyAvg");
        if (avg != null) return toBigDecimal(avg);
        return BigDecimal.valueOf(75);
    }

    private String extractRiskLevel(String text) {
        String lower = text.toLowerCase();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("风险等级[：:]*\\s*(high|medium|low|高风险|中风险|低风险)").matcher(lower);
        if (m.find()) {
            String val = m.group(1);
            if (val.contains("high") || val.contains("高风险")) return "high";
            if (val.contains("medium") || val.contains("中风险")) return "medium";
            return "low";
        }
        if (lower.contains("high") || lower.contains("高风险")) return "high";
        if (lower.contains("medium") || lower.contains("中风险")) return "medium";
        return "low";
    }

    private String extractContent(String text, String key) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(key + "[：:]*\\s*(.+)").matcher(text);
        if (m.find()) {
            String val = m.group(1).trim();
            return val.replaceAll("[\r\n]+.*", "").trim();
        }
        for (String line : text.split("\n")) {
            if (line.contains(key)) {
                return line.replaceFirst(".*[:：]", "").trim();
            }
        }
        return "";
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        try {
            return new BigDecimal(val.toString()).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
