package com.student.common.mybatis.entity;

import com.mybatisflex.annotation.Column;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BaseEntity {

    @Column(isLogicDelete = true)
    private Integer deleted;

    @Column(onInsertValue = "NOW()")
    private LocalDateTime createTime;

    @Column(onInsertValue = "NOW()", onUpdateValue = "NOW()")
    private LocalDateTime updateTime;
}
