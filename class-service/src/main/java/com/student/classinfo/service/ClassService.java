package com.student.classinfo.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.classinfo.dto.ClassDTO;
import com.student.classinfo.vo.ClassVO;

public interface ClassService {
    PageResult<ClassVO> page(PageParam pageParam, ClassDTO dto);
    ClassVO getById(Long id);
    void create(ClassDTO dto);
    void update(ClassDTO dto);
    void delete(Long id);
}
