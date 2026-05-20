package com.student.user.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.user.dto.StudentDTO;
import com.student.user.vo.StudentVO;

import java.util.List;

public interface StudentService {
    PageResult<StudentVO> page(PageParam pageParam, StudentDTO dto);
    StudentVO getById(Long id);
    void create(StudentDTO dto);
    void update(StudentDTO dto);
    void delete(Long id);
    List<StudentVO> list(StudentDTO dto);
}
