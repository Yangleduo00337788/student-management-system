package com.student.ai.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.student.ai.dto.ChatDTO;
import com.student.ai.entity.AiChatRecord;
import com.student.ai.mapper.AiChatRecordMapper;
import com.student.ai.mapper.SysConfigMapper;
import com.student.ai.service.AiChatService;
import com.student.ai.vo.ChatVO;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.student.ai.vo.ChatHistoryVO;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final ChatLanguageModel chatModel;
    private final StreamingChatLanguageModel streamingModel;
    private final AiChatRecordMapper chatRecordMapper;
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
            log.info("动态模型: apiKey len={} suffix=****{} baseUrl={} model={}",
                    apiKey.length(),
                    apiKey.length() > 4 ? apiKey.substring(apiKey.length() - 4) : "??",
                    baseUrl, modelName);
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
            } else {
                log.warn("API Key 太短或为空 (len={}), 回退到默认模型", apiKey.length());
            }
        } catch (Exception e) {
            log.warn("读取 sys_config 失败，回退默认模型", e);
        }
        return chatModel;
    }

    private static final String SYSTEM_PROMPT = """
            你是"AI智慧学生管理系统"的智能助手，名为"Student AI"。
            
            你可以帮助用户完成以下任务：
            1. 回答关于校园学习、课程、考试等相关问题
            2. 提供学习建议和规划
            3. 分析学生成绩数据
            4. 生成学生评语
            5. 预测学习趋势
            
            请用专业、友好、耐心的语气回答，回答要简洁准确。
            如果涉及学生数据，请提醒用户通过对应功能模块获取精确数据。
            """;

    @Override
    public ChatVO chat(ChatDTO dto) {
        String sessionId = dto.getSessionId();
        if (StrUtil.isBlank(sessionId)) {
            sessionId = IdUtil.fastSimpleUUID();
        }

        MessageWindowChatMemory memory = MessageWindowChatMemory.builder()
                .id(sessionId)
                .maxMessages(20)
                .build();

        memory.add(new SystemMessage(SYSTEM_PROMPT));
        List<AiChatRecord> history = chatRecordMapper.selectRecentHistory(sessionId, 10);
        for (AiChatRecord record : history) {
            if ("user".equals(record.getRole())) {
                memory.add(new UserMessage(record.getContent()));
            } else if ("assistant".equals(record.getRole())) {
                memory.add(new AiMessage(record.getContent()));
            }
        }

        memory.add(new UserMessage(dto.getMessage()));

        ChatLanguageModel model = getDynamicModel();
        AiMessage response = model.generate(memory.messages()).content();

        Long userId = null;
        try {
            userId = StpUtil.getLoginIdAsLong();
        } catch (Exception ignored) {}

        AiChatRecord userRecord = new AiChatRecord();
        userRecord.setUserId(userId);
        userRecord.setSessionId(sessionId);
        userRecord.setRole("user");
        userRecord.setContent(dto.getMessage());
        userRecord.setMessageType("text");
        chatRecordMapper.insert(userRecord);

        AiChatRecord assistantRecord = new AiChatRecord();
        assistantRecord.setUserId(userId);
        assistantRecord.setSessionId(sessionId);
        assistantRecord.setRole("assistant");
        assistantRecord.setContent(response.text());
        assistantRecord.setMessageType("text");
        chatRecordMapper.insert(assistantRecord);

        ChatVO vo = new ChatVO();
        vo.setSessionId(sessionId);
        vo.setMessage(response.text());
        vo.setRole("assistant");
        return vo;
    }

    @Override
    public String chatStream(ChatDTO dto) {
        return "stream-" + dto.getSessionId();
    }

    @Override
    public List<ChatHistoryVO> getHistory(String sessionId) {
        List<AiChatRecord> records = chatRecordMapper.selectRecentHistory(sessionId, 50);
        List<ChatHistoryVO> voList = new ArrayList<>();
        for (AiChatRecord record : records) {
            ChatHistoryVO vo = new ChatHistoryVO();
            vo.setId(record.getId());
            vo.setSessionId(record.getSessionId());
            vo.setRole(record.getRole());
            vo.setContent(record.getContent());
            vo.setMessageType(record.getMessageType());
            vo.setCreateTime(record.getCreateTime());
            voList.add(vo);
        }
        return voList;
    }
}
