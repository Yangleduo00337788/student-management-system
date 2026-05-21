package com.student.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.ai.dto.CommentDTO;
import com.student.ai.entity.AiCommentRecord;
import com.student.ai.mapper.AiCommentRecordMapper;
import com.student.ai.mapper.SysConfigMapper;
import com.student.ai.service.AiCommentService;
import com.student.ai.vo.CommentVO;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiCommentServiceImpl implements AiCommentService {

    private final ChatLanguageModel chatModel;
    private final AiCommentRecordMapper commentRecordMapper;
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
            log.info("AiComment 动态模型: apiKey len={} baseUrl={} model={}",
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
            log.warn("AiComment 读取 sys_config 失败，回退默认模型", e);
        }
        return chatModel;
    }

    @Override
    public CommentVO generateComment(CommentDTO dto) {
        Map<String, Object> studentData = commentRecordMapper.selectStudentCommentData(dto.getStudentId());

        String prompt = String.format("""
                请为以下学生生成%s评语：
                
                学生姓名：%s
                年级：%s
                班级：%s
                总评成绩：%s
                课程数：%s
                平均分：%s
                
                要求：
                1. 语气亲切、鼓励为主
                2. 指出学生的优点和进步
                3. 给出具体建议
                4. 字数100-200字
                """,
                dto.getCommentType().equals("semester") ? "学期" : "日常",
                studentData.getOrDefault("studentName", ""),
                studentData.getOrDefault("grade", ""),
                studentData.getOrDefault("className", ""),
                studentData.getOrDefault("totalScore", "N/A"),
                studentData.getOrDefault("courseCount", "0"),
                studentData.getOrDefault("avgScore", "N/A")
        );

        String aiComment;
        try {
            AiMessage response = getDynamicModel().generate(java.util.List.of(
                    new SystemMessage("你是一位经验丰富的班主任，善于发现学生的优点并给出建设性建议。"),
                    new UserMessage(prompt)
            )).content();
            aiComment = response.text();
        } catch (Exception e) {
            log.error("AI comment generation failed", e);
            aiComment = "该生学习态度端正，能够按时完成作业，积极参加课堂活动。希望继续保持，在薄弱环节加强练习，争取更大进步。";
        }

        AiCommentRecord record = new AiCommentRecord();
        record.setStudentId(dto.getStudentId());
        record.setCommentType(dto.getCommentType());
        record.setAiComment(aiComment);
        record.setStatus(0);
        commentRecordMapper.insert(record);

        CommentVO vo = new CommentVO();
        vo.setStudentId(dto.getStudentId());
        vo.setStudentName((String) studentData.getOrDefault("studentName", ""));
        vo.setCommentType(dto.getCommentType());
        vo.setAiComment(aiComment);
        vo.setTotalScore(String.valueOf(studentData.getOrDefault("totalScore", "")));
        vo.setPerformance("表现" + (studentData.getOrDefault("avgScore", "0")));
        return vo;
    }
}
