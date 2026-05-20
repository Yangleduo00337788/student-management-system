package com.student.ai.mapper;

import com.student.ai.vo.ChatHistoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatHistoryMapper {

    @Select("SELECT id, session_id, role, content, message_type, create_time FROM ai_chat_record WHERE session_id = #{sessionId} AND deleted = 0 ORDER BY create_time ASC")
    List<ChatHistoryVO> selectBySessionId(String sessionId);
}
