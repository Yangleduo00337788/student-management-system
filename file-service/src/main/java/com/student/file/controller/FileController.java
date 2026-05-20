package com.student.file.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.file.entity.SysFile;
import com.student.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "文件管理")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(fileService.upload(file));
    }

    @Operation(summary = "上传头像")
    @PostMapping("/upload/avatar")
    public Result<Map<String, Object>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return Result.success(fileService.uploadAvatar(file));
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.success();
    }

    @Operation(summary = "公开文件访问(无需Token)")
    @GetMapping("/public/{fileKey}")
    public Result<String> getPublicUrl(@PathVariable String fileKey) {
        return Result.success(fileService.getFileUrl(fileKey));
    }

    @Operation(summary = "分页查询文件列表")
    @GetMapping("/page")
    public Result<PageResult<SysFile>> page(PageParam pageParam) {
        return Result.success(fileService.page(pageParam));
    }
}
