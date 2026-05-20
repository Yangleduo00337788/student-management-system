package com.student.file.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.file.entity.SysFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface FileService {
    Map<String, Object> upload(MultipartFile file);
    Map<String, Object> uploadAvatar(MultipartFile file);
    void delete(Long id);
    String getFileUrl(String fileKey);
    PageResult<SysFile> page(PageParam pageParam);
}
