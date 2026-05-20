package com.student.user.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.user.dto.TeacherDTO;
import com.student.user.service.TeacherService;
import com.student.user.vo.TeacherVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师管理")
@RestController
@RequestMapping("/user/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @Operation(summary = "分页查询教师")
    @GetMapping("/page")
    public Result<PageResult<TeacherVO>> page(PageParam pageParam, TeacherDTO dto) {
        return Result.success(teacherService.page(pageParam, dto));
    }

    @Operation(summary = "获取教师详情")
    @GetMapping("/{id}")
    public Result<TeacherVO> getById(@PathVariable Long id) {
        return Result.success(teacherService.getById(id));
    }

    @Operation(summary = "新增教师")
    @PostMapping
    public Result<String> create(@Valid @RequestBody TeacherDTO dto) {
        teacherService.create(dto);
        return Result.success("新增成功");
    }

    @Operation(summary = "编辑教师")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody TeacherDTO dto) {
        dto.setId(id);
        teacherService.update(dto);
        return Result.success("编辑成功");
    }

    @Operation(summary = "删除教师")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return Result.success("删除成功");
    }
}
