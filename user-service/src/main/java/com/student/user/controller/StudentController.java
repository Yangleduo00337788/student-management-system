package com.student.user.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.user.dto.StudentDTO;
import com.student.user.service.StudentService;
import com.student.user.vo.StudentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生管理")
@RestController
@RequestMapping("/user/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @Operation(summary = "分页查询学生")
    @GetMapping("/page")
    public Result<PageResult<StudentVO>> page(PageParam pageParam, StudentDTO dto) {
        return Result.success(studentService.page(pageParam, dto));
    }

    @Operation(summary = "获取学生详情")
    @GetMapping("/{id}")
    public Result<StudentVO> getById(@PathVariable Long id) {
        return Result.success(studentService.getById(id));
    }

    @Operation(summary = "新增学生")
    @PostMapping
    public Result<String> create(@Valid @RequestBody StudentDTO dto) {
        studentService.create(dto);
        return Result.success("新增成功");
    }

    @Operation(summary = "编辑学生")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody StudentDTO dto) {
        dto.setId(id);
        studentService.update(dto);
        return Result.success("编辑成功");
    }

    @Operation(summary = "删除学生")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "获取所有学生列表")
    @GetMapping("/list")
    public Result<java.util.List<StudentVO>> list(StudentDTO dto) {
        return Result.success(studentService.list(dto));
    }
}
