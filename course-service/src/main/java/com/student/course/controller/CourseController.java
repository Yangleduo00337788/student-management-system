package com.student.course.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.course.dto.CourseDTO;
import com.student.course.service.CourseService;
import com.student.course.vo.CourseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "课程管理")
@RestController
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "分页查询课程")
    @GetMapping("/page")
    public Result<PageResult<CourseVO>> page(PageParam pageParam, CourseDTO dto) {
        return Result.success(courseService.page(pageParam, dto));
    }

    @Operation(summary = "获取课程详情")
    @GetMapping("/{id}")
    public Result<CourseVO> getById(@PathVariable Long id) {
        return Result.success(courseService.getById(id));
    }

    @Operation(summary = "新增课程")
    @PostMapping
    public Result<String> create(@Valid @RequestBody CourseDTO dto) {
        courseService.create(dto);
        return Result.success("新增成功");
    }

    @Operation(summary = "编辑课程")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody CourseDTO dto) {
        dto.setId(id);
        courseService.update(dto);
        return Result.success("编辑成功");
    }

    @Operation(summary = "删除课程")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "获取全部课程列表")
    @GetMapping("/list")
    public Result<List<CourseVO>> list() {
        return Result.success(courseService.list());
    }
}
