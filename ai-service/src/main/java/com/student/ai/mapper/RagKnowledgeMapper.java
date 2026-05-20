package com.student.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RagKnowledgeMapper {

    @Select("SELECT content FROM ai_knowledge_base WHERE deleted = 0 AND (title LIKE CONCAT('%', #{query}, '%') OR content LIKE CONCAT('%', #{query}, '%') OR tags LIKE CONCAT('%', #{query}, '%')) LIMIT 5")
    List<Map<String, Object>> searchKnowledge(String query);
}
