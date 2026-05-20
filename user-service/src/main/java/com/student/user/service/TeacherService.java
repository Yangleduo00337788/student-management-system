package com.student.user.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.user.dto.TeacherDTO;
import com.student.user.vo.TeacherVO;

public interface TeacherService {
    PageResult<TeacherVO> page(PageParam pageParam, TeacherDTO dto);
    TeacherVO getById(Long id);
    void create(TeacherDTO dto);
    void update(TeacherDTO dto);
    void delete(Long id);
}
