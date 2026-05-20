package com.student.message.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.student.common.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("sys_message")
public class SysMessage extends BaseEntity {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String title;
    private String content;
    private String messageType;
    private Integer isRead;
    private LocalDateTime readTime;
    private Long bizId;
}
