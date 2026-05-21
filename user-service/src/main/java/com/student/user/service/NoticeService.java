package com.student.user.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.user.dto.NoticeDTO;
import com.student.user.vo.NoticeVO;

public interface NoticeService {
    PageResult<NoticeVO> page(PageParam pageParam, NoticeDTO dto);
    NoticeVO getById(Long id);
    void create(NoticeDTO dto);
    void update(NoticeDTO dto);
    void delete(Long id);
}
