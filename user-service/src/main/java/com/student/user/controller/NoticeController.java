package com.student.user.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import cn.dev33.satoken.stp.StpUtil;
import com.student.common.core.base.Result;
import com.student.user.dto.NoticeDTO;
import com.student.user.service.NoticeService;
import com.student.user.vo.NoticeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "公告管理")
@RestController
@RequestMapping("/user/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "分页查询公告")
    @GetMapping("/page")
    public Result<PageResult<NoticeVO>> page(PageParam pageParam, NoticeDTO dto) {
        return Result.success(noticeService.page(pageParam, dto));
    }

    @Operation(summary = "获取公告详情")
    @GetMapping("/{id}")
    public Result<NoticeVO> getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }

    @Operation(summary = "新增公告")
    @PostMapping
    public Result<String> create(@Valid @RequestBody NoticeDTO dto) {
        dto.setPublisherId(Long.valueOf(StpUtil.getLoginId().toString()));
        noticeService.create(dto);
        return Result.success("新增成功");
    }

    @Operation(summary = "编辑公告")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody NoticeDTO dto) {
        dto.setId(id);
        noticeService.update(dto);
        return Result.success("编辑成功");
    }

    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success("删除成功");
    }
}
