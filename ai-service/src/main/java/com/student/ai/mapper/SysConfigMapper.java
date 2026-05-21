package com.student.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysConfigMapper {
    @Select("SELECT config_key, config_value FROM sys_config WHERE deleted = 0")
    List<Map<String, String>> selectAllConfig();

    @Select("SELECT config_value FROM sys_config WHERE config_key = 'aiApiKey' AND deleted = 0 LIMIT 1")
    String selectAiApiKey();

    @Select("SELECT config_value FROM sys_config WHERE config_key = 'aiModel' AND deleted = 0 LIMIT 1")
    String selectAiModel();

    @Select("SELECT config_value FROM sys_config WHERE config_key = 'aiApiUrl' AND deleted = 0 LIMIT 1")
    String selectAiApiUrl();
}
