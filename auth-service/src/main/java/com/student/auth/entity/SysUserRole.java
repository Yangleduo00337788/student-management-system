package com.student.auth.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Table("sys_user_role")
public class SysUserRole {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long userId;
    private Long roleId;
    private LocalDateTime createTime;
}
