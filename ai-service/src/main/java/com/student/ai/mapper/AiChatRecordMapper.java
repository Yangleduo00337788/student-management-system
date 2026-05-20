package com.student.ai.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.ai.entity.AiChatRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AiChatRecordMapper extends BaseMapper<AiChatRecord> {

    @Select("SELECT * FROM ai_chat_record WHERE session_id = #{sessionId} AND deleted = 0 ORDER BY create_time DESC LIMIT #{limit}")
    List<AiChatRecord> selectRecentHistory(String sessionId, int limit);
}
