package com.student.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.ai.dto.RiskWarningDTO;
import com.student.ai.mapper.RiskWarningMapper;
import com.student.ai.mapper.SysConfigMapper;
import com.student.ai.service.RiskWarningService;
import com.student.ai.vo.RiskWarningVO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskWarningServiceImpl implements RiskWarningService {

    private final ChatLanguageModel chatModel;
    private final RiskWarningMapper riskWarningMapper;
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
            if (StrUtil.isNotBlank(apiKey) && apiKey.length() >= 8) {
                cachedModel = OpenAiChatModel.builder()
                        .apiKey(apiKey)
                        .baseUrl(baseUrl)
                        .modelName(modelName)
                        .temperature(0.3)
                        .maxTokens(4096)
                        .timeout(Duration.ofSeconds(60))
                        .build();
                lastModelRefresh = now;
                return cachedModel;
            }
        } catch (Exception e) {
            log.warn("RiskWarning 读取 sys_config 失败，回退默认模型", e);
        }
        return chatModel;
    }

    @Override
    public RiskWarningVO checkWarnings(RiskWarningDTO dto) {
        List<Map<String, Object>> riskData;
        if (dto.getStudentId() != null) {
            riskData = riskWarningMapper.selectStudentRiskData(dto.getStudentId());
        } else if (dto.getClassId() != null) {
            riskData = riskWarningMapper.selectClassRiskData(dto.getClassId());
        } else {
            riskData = riskWarningMapper.selectAllRiskData();
        }

        RiskWarningVO result = new RiskWarningVO();
        List<RiskWarningVO.RiskItem> items = new ArrayList<>();

        if (riskData.isEmpty()) {
            result.setTotalRisks(0);
            result.setHighRiskCount(0);
            result.setMediumRiskCount(0);
            result.setLowRiskCount(0);
            result.setRiskItems(items);
            return result;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("以下是学生数据列表，请逐条分析每位学生的挂科风险和学习问题。\n\n");
        for (int i = 0; i < riskData.size(); i++) {
            Map<String, Object> row = riskData.get(i);
            sb.append("--- 学生").append(i + 1).append(" ---\n");
            sb.append("编号：").append(row.getOrDefault("studentId", "")).append("\n");
            sb.append("姓名：").append(row.getOrDefault("studentName", "")).append("\n");
            sb.append("班级：").append(row.getOrDefault("className", "")).append("\n");
            sb.append("平均分：").append(row.getOrDefault("avgScore", "0")).append("\n");
            sb.append("出勤率：").append(row.getOrDefault("attendanceRate", "100")).append("%\n");
            sb.append("缺勤次数：").append(row.getOrDefault("absenceCount", "0")).append("\n\n");
        }
        sb.append("请对每位学生按以下格式逐条分析（用空行分隔）：\n");
        sb.append("学生编号: X\n");
        sb.append("风险等级: high/medium/low\n");
        sb.append("风险类型: 挂科风险/成绩偏低/出勤预警/长期缺勤/综合风险\n");
        sb.append("风险原因: XX\n");
        sb.append("学习建议: XX\n");

        String prompt = sb.toString();

        String aiResponse;
        try {
            AiMessage response = getDynamicModel().generate(
                    java.util.List.of(
                            new SystemMessage("你是一个校园教育风险分析专家，擅长根据学生数据评估挂科风险并给出针对性建议。请严格按格式逐条分析。"),
                            new UserMessage(prompt)
                    )
            ).content();
            aiResponse = response.text();
            log.info("RiskWarning AI response: [{}]", aiResponse);
        } catch (Exception e) {
            log.error("RiskWarning AI 分析失败，回退规则判断", e);
            return fallbackRules(riskData);
        }

        for (int i = 0; i < riskData.size(); i++) {
            Map<String, Object> row = riskData.get(i);
            String studentBlock = extractStudentBlock(aiResponse, i + 1);
            if (studentBlock == null) {
                RiskWarningVO.RiskItem fallback = buildFallbackItem(row);
                if (fallback != null) items.add(fallback);
                continue;
            }
            RiskWarningVO.RiskItem item = new RiskWarningVO.RiskItem();
            item.setStudentId(toLong(row.get("studentId")));
            item.setStudentName((String) row.getOrDefault("studentName", ""));
            item.setClassName((String) row.getOrDefault("className", ""));
            item.setRiskLevel(extractRiskLevel(studentBlock));
            item.setRiskType(extractContent(studentBlock, "风险类型"));
            item.setDescription(extractContent(studentBlock, "风险原因"));
            item.setSuggestion(extractContent(studentBlock, "学习建议"));
            if (StrUtil.isBlank(item.getRiskLevel())) item.setRiskLevel("low");
            if (StrUtil.isBlank(item.getRiskType())) item.setRiskType("综合风险");
            if (StrUtil.isBlank(item.getSuggestion())) item.setSuggestion("建议与学生沟通，了解学习情况");
            items.add(item);
        }

        result.setTotalRisks(items.size());
        result.setHighRiskCount((int) items.stream().filter(i -> "high".equals(i.getRiskLevel())).count());
        result.setMediumRiskCount((int) items.stream().filter(i -> "medium".equals(i.getRiskLevel())).count());
        result.setLowRiskCount((int) items.stream().filter(i -> "low".equals(i.getRiskLevel())).count());
        result.setRiskItems(items);
        return result;
    }

    private RiskWarningVO fallbackRules(List<Map<String, Object>> riskData) {
        RiskWarningVO result = new RiskWarningVO();
        List<RiskWarningVO.RiskItem> items = new ArrayList<>();
        for (Map<String, Object> row : riskData) {
            RiskWarningVO.RiskItem item = buildFallbackItem(row);
            if (item != null) items.add(item);
        }
        result.setTotalRisks(items.size());
        result.setHighRiskCount((int) items.stream().filter(i -> "high".equals(i.getRiskLevel())).count());
        result.setMediumRiskCount((int) items.stream().filter(i -> "medium".equals(i.getRiskLevel())).count());
        result.setLowRiskCount((int) items.stream().filter(i -> "low".equals(i.getRiskLevel())).count());
        result.setRiskItems(items);
        return result;
    }

    private RiskWarningVO.RiskItem buildFallbackItem(Map<String, Object> data) {
        RiskWarningVO.RiskItem item = new RiskWarningVO.RiskItem();
        item.setStudentId(toLong(data.get("studentId")));
        item.setStudentName((String) data.getOrDefault("studentName", ""));
        item.setClassName((String) data.getOrDefault("className", ""));
        BigDecimal avgScore = toBigDecimal(data.get("avgScore"));
        BigDecimal attendance = toBigDecimal(data.get("attendanceRate"));
        Long absenceCount = toLong(data.get("absenceCount"));

        if (avgScore.compareTo(BigDecimal.valueOf(60)) < 0) {
            item.setRiskType("挂科风险");
            item.setRiskLevel("high");
            item.setDescription(String.format("平均分%.1f，低于及格线", avgScore));
            item.setSuggestion("建议安排课后辅导，重点关注该生学习情况");
        } else if (avgScore.compareTo(BigDecimal.valueOf(70)) < 0) {
            item.setRiskType("成绩偏低");
            item.setRiskLevel("medium");
            item.setDescription(String.format("平均分%.1f，成绩偏低", avgScore));
            item.setSuggestion("建议与学生沟通，了解学习困难");
        } else if (attendance.compareTo(BigDecimal.valueOf(80)) < 0) {
            item.setRiskType("出勤预警");
            item.setRiskLevel("high");
            item.setDescription(String.format("出勤率%.1f%%，低于80%%", attendance));
            item.setSuggestion("联系家长了解缺勤原因");
        } else if (absenceCount != null && absenceCount > 5) {
            item.setRiskType("长期缺勤");
            item.setRiskLevel("medium");
            item.setDescription(String.format("缺勤%d次", absenceCount));
            item.setSuggestion("进行考勤约谈");
        } else {
            return null;
        }
        return item;
    }

    private String extractStudentBlock(String text, int studentIndex) {
        Pattern p = Pattern.compile("学生编号:\\s*" + studentIndex + "[\\s\\S]*?(?=学生编号:|$)");
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group();
        }
        p = Pattern.compile("---?\\s*学生" + studentIndex + "---?[\\s\\S]*?(?=---?\\s*学生|$)");
        m = p.matcher(text);
        if (m.find()) {
            return m.group();
        }
        return null;
    }

    private String extractRiskLevel(String text) {
        String lower = text.toLowerCase();
        Matcher m = Pattern.compile("风险等级[：:]*\\s*(high|medium|low|高风险|中风险|低风险)").matcher(lower);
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
        Matcher m = Pattern.compile(key + "[：:]*\\s*(.+)").matcher(text);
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

    private Long toLong(Object val) {
        if (val == null) return 0L;
        if (val instanceof BigDecimal bd) return bd.longValue();
        if (val instanceof Long l) return l;
        if (val instanceof Integer i) return i.longValue();
        try { return Long.parseLong(val.toString()); } catch (Exception e) { return 0L; }
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        try { return new BigDecimal(val.toString()); } catch (Exception e) { return BigDecimal.ZERO; }
    }
}
