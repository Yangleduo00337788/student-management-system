package com.student.user.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.student.common.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("sys_notice")
public class SysNotice extends BaseEntity {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer priority;
    private Long publisherId;
    private Integer status;
    private LocalDateTime publishTime;
    private String targetType;
}
