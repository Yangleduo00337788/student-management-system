package com.student.file.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Table("sys_file")
public class SysFile {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String fileName;
    private String fileKey;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    private String mimeType;
    private String bucketName;
    private Long uploadBy;
    private String businessType;
    private Integer deleted;
    private LocalDateTime createTime;
}
