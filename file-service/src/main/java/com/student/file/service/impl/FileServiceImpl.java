package com.student.file.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.file.config.MinioConfig;
import com.student.file.entity.SysFile;
import com.student.file.mapper.SysFileMapper;
import com.student.file.service.FileService;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.DeleteObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final SysFileMapper sysFileMapper;

    @Override
    public Map<String, Object> upload(MultipartFile file) {
        return doUpload(file, "other");
    }

    @Override
    public Map<String, Object> uploadAvatar(MultipartFile file) {
        return doUpload(file, "avatar");
    }

    @Override
    public void delete(Long id) {
        SysFile file = sysFileMapper.selectOneById(id);
        if (file == null) {
            throw BusinessException.notFound();
        }
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(file.getBucketName() != null ? file.getBucketName() : minioConfig.getBucketName())
                            .object(file.getFileKey())
                            .build());
        } catch (Exception e) {
            log.error("Failed to delete file from MinIO", e);
        }
        sysFileMapper.deleteById(id);
    }

    @Override
    public String getFileUrl(String fileKey) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucketName())
                            .object(fileKey)
                            .expiry(7, TimeUnit.DAYS)
                            .build());
        } catch (Exception e) {
            log.error("Failed to get file URL", e);
            return minioConfig.getEndpoint() + "/" + minioConfig.getBucketName() + "/" + fileKey;
        }
    }

    @Override
    public PageResult<SysFile> page(PageParam pageParam) {
        long total = sysFileMapper.selectCountByQuery(
                QueryWrapper.create().eq("deleted", 0));
        List<SysFile> records = sysFileMapper.paginate(
                        pageParam.getPage(), pageParam.getPageSize(),
                        QueryWrapper.create().eq("deleted", 0).orderBy("create_time", false))
                .getRecords();
        return PageResult.of(records, total, pageParam.getPage(), pageParam.getPageSize());
    }

    private Map<String, Object> doUpload(MultipartFile file, String businessType) {
        if (file.isEmpty()) {
            throw BusinessException.of("文件不能为空");
        }
        try {
            String originalName = file.getOriginalFilename();
            String suffix = "";
            if (StrUtil.isNotBlank(originalName) && originalName.contains(".")) {
                suffix = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileKey = DateUtil.format(DateUtil.date(), "yyyy/MM/dd/") + IdUtil.fastSimpleUUID() + suffix;

            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build());
            if (!bucketExists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build());
            }

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(fileKey)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());

            String url = getFileUrl(fileKey);

            SysFile sysFile = new SysFile();
            sysFile.setFileName(originalName);
            sysFile.setFileKey(fileKey);
            sysFile.setFileUrl(url);
            sysFile.setFileSize(file.getSize());
            sysFile.setMimeType(file.getContentType());
            sysFile.setBucketName(minioConfig.getBucketName());
            sysFile.setBusinessType(businessType);
            sysFile.setUploadBy(StpUtil.getLoginIdAsLong());
            sysFile.setDeleted(0);
            sysFileMapper.insert(sysFile);

            Map<String, Object> result = new HashMap<>();
            result.put("id", sysFile.getId());
            result.put("fileKey", fileKey);
            result.put("fileUrl", url);
            result.put("fileName", originalName);
            result.put("fileSize", file.getSize());
            result.put("fileType", file.getContentType());
            return result;
        } catch (Exception e) {
            log.error("File upload failed", e);
            throw BusinessException.of("文件上传失败: " + e.getMessage());
        }
    }
}
