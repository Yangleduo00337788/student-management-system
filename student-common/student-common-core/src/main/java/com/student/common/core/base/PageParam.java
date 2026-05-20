package com.student.common.core.base;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageParam {

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码最小为1")
    private long page = 1;

    @Schema(description = "每页条数", example = "10")
    @Min(value = 1, message = "每页条数最小为1")
    private long pageSize = 10;
}
