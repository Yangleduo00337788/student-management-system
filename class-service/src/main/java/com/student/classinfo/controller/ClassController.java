package com.student.classinfo.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.classinfo.dto.ClassDTO;
import com.student.classinfo.service.ClassService;
import com.student.classinfo.vo.ClassVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "班级管理")
@RestController
@RequestMapping("/class")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    @Operation(summary = "分页查询班级")
    @GetMapping("/page")
    public Result<PageResult<ClassVO>> page(PageParam pageParam, ClassDTO dto) {
        return Result.success(classService.page(pageParam, dto));
    }

    @Operation(summary = "获取班级详情")
    @GetMapping("/{id}")
    public Result<ClassVO> getById(@PathVariable Long id) {
        return Result.success(classService.getById(id));
    }

    @Operation(summary = "新增班级")
    @PostMapping
    public Result<String> create(@Valid @RequestBody ClassDTO dto) {
        classService.create(dto);
        return Result.success("新增成功");
    }

    @Operation(summary = "编辑班级")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody ClassDTO dto) {
        dto.setId(id);
        classService.update(dto);
        return Result.success("编辑成功");
    }

    @Operation(summary = "删除班级")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        classService.delete(id);
        return Result.success("删除成功");
    }
}
