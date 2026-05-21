package com.student.user.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Table("sys_oper_log")
public class SysOperLog {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String operation;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseData;
    private String ip;
    private Long duration;
    private Integer status;
    private String errorMsg;
    @Column(onInsertValue = "NOW()")
    private LocalDateTime createTime;
}
