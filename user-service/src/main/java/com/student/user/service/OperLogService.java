package com.student.user.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.user.dto.OperLogDTO;
import com.student.user.vo.OperLogVO;

public interface OperLogService {
    PageResult<OperLogVO> page(PageParam pageParam, OperLogDTO dto);
}
