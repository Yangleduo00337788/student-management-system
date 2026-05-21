package com.student.user.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.user.dto.OperLogDTO;
import com.student.user.service.OperLogService;
import com.student.user.vo.OperLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "操作日志")
@RestController
@RequestMapping("/user/oper-log")
@RequiredArgsConstructor
public class OperLogController {

    private final OperLogService operLogService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public Result<PageResult<OperLogVO>> page(PageParam pageParam, OperLogDTO dto) {
        return Result.success(operLogService.page(pageParam, dto));
    }
}
