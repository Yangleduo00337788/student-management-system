package com.student.ai.service;

import com.student.ai.dto.ChatDTO;
import com.student.ai.vo.ChatVO;

import com.student.ai.vo.ChatHistoryVO;

import java.util.List;

public interface AiChatService {
    ChatVO chat(ChatDTO dto);
    String chatStream(ChatDTO dto);
    List<ChatHistoryVO> getHistory(String sessionId);
}
