package com.student.score.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.score.dto.ScoreDTO;
import com.student.score.vo.ScoreVO;

public interface ScoreService {
    PageResult<ScoreVO> page(PageParam pageParam, ScoreDTO dto);
    ScoreVO getById(Long id);
    void create(ScoreDTO dto);
    void update(ScoreDTO dto);
    void delete(Long id);
}
