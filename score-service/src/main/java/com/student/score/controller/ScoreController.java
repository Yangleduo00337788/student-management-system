package com.student.score.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.score.dto.ScoreDTO;
import com.student.score.service.ScoreService;
import com.student.score.vo.ScoreVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "成绩管理")
@RestController
@RequestMapping("/score")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @Operation(summary = "分页查询成绩")
    @GetMapping("/page")
    public Result<PageResult<ScoreVO>> page(PageParam pageParam, ScoreDTO dto) {
        return Result.success(scoreService.page(pageParam, dto));
    }

    @Operation(summary = "获取成绩详情")
    @GetMapping("/{id}")
    public Result<ScoreVO> getById(@PathVariable Long id) {
        return Result.success(scoreService.getById(id));
    }

    @Operation(summary = "新增成绩")
    @PostMapping
    public Result<String> create(@Valid @RequestBody ScoreDTO dto) {
        scoreService.create(dto);
        return Result.success("新增成功");
    }

    @Operation(summary = "编辑成绩")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody ScoreDTO dto) {
        dto.setId(id);
        scoreService.update(dto);
        return Result.success("编辑成功");
    }

    @Operation(summary = "删除成绩")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        scoreService.delete(id);
        return Result.success("删除成功");
    }
}
