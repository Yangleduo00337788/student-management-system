package com.student.message.mapper;

import com.mybatisflex.core.BaseMapper;
import com.student.message.entity.SysMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMessageMapper extends BaseMapper<SysMessage> {
    @Select("SELECT id FROM sys_user WHERE deleted = 0")
    List<Long> selectAllUserIds();
}
