package com.student.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.ai.dto.ScheduleDTO;
import com.student.ai.mapper.ScheduleAdviceMapper;
import com.student.ai.mapper.SysConfigMapper;
import com.student.ai.service.ScheduleAdviceService;
import com.student.ai.vo.ScheduleVO;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleAdviceServiceImpl implements ScheduleAdviceService {

    private final ChatLanguageModel chatModel;
    private final ScheduleAdviceMapper scheduleMapper;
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
            log.warn("ScheduleAdvice 读取 sys_config 失败", e);
        }
        return chatModel;
    }

    @Override
    public ScheduleVO generateAdvice(ScheduleDTO dto) {
        List<Map<String, Object>> courses = scheduleMapper.selectAllCourses();
        List<String> grades = scheduleMapper.selectAllGrades();

        if (courses.isEmpty()) {
            ScheduleVO vo = new ScheduleVO();
            vo.setAdvice("暂无课程数据，请先录入课程信息。");
            vo.setItems(new ArrayList<>());
            return vo;
        }

        String courseInfo = courses.stream()
                .map(c -> String.format("%s（学分:%s, 学时:%s, 教师:%s）",
                        c.getOrDefault("courseName", ""),
                        c.getOrDefault("credits", "N/A"),
                        c.getOrDefault("courseHours", "N/A"),
                        c.getOrDefault("teacherName", "未分配")))
                .collect(Collectors.joining("\n"));

        String gradeInfo = grades.isEmpty() ? "无" : String.join("、", grades);

        String prompt = String.format("""
                现有以下课程和教师资源，请根据教育规律给出合理的排课建议：
                
                年级：%s
                学期：%s
                可用年级：%s
                
                课程资源：
                %s
                
                请按以下格式返回排课建议：
                排课总建议: XXX
                课程安排:
                1. 课程名称: XXX | 建议时间: XXX | 建议教室: XXX | 授课教师: XXX | 理由: XXX
                2. ...
                """,
                dto.getGrade() != null ? dto.getGrade() : "全部",
                dto.getSemester() != null ? dto.getSemester() : "当前学期",
                gradeInfo, courseInfo);

        String aiResponse;
        try {
            AiMessage response = getDynamicModel().generate(
                    java.util.List.of(
                            new SystemMessage("你是一个学校的教务排课专家，擅长合理规划课程时间、师资和教室资源。请给出专业且可行的排课建议。"),
                            new UserMessage(prompt)
                    )
            ).content();
            aiResponse = response.text();
            log.info("ScheduleAdvice response: [{}]", aiResponse);
        } catch (Exception e) {
            log.error("ScheduleAdvice AI 分析失败", e);
            aiResponse = "排课总建议: 由于数据不足，无法生成排课建议。请补充课程和教师信息。";
        }

        ScheduleVO vo = new ScheduleVO();
        String advice = extractContent(aiResponse, "排课总建议");
        vo.setAdvice(StrUtil.isBlank(advice) ? aiResponse : advice);

        List<ScheduleVO.ScheduleItem> items = new ArrayList<>();
        Pattern p = Pattern.compile("(\\d+)\\.\\s*课程名称[：:]*\\s*(.+?)\\s*\\|\\s*建议时间[：:]*\\s*(.+?)\\s*\\|\\s*建议教室[：:]*\\s*(.+?)\\s*\\|\\s*授课教师[：:]*\\s*(.+?)\\s*\\|\\s*理由[：:]*\\s*(.+)");
        Matcher m = p.matcher(aiResponse);
        while (m.find()) {
            ScheduleVO.ScheduleItem item = new ScheduleVO.ScheduleItem();
            item.setCourseName(m.group(2).trim());
            item.setSuggestedTime(m.group(3).trim());
            item.setSuggestedClassroom(m.group(4).trim());
            item.setTeacherName(m.group(5).trim());
            item.setReason(m.group(6).trim());
            items.add(item);
        }
        vo.setItems(items);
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
}
