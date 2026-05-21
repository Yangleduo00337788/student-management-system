package com.student.course.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.course.dto.CourseDTO;
import com.student.course.vo.CourseVO;
import java.util.List;

public interface CourseService {
    PageResult<CourseVO> page(PageParam pageParam, CourseDTO dto);
    CourseVO getById(Long id);
    void create(CourseDTO dto);
    void update(CourseDTO dto);
    void delete(Long id);
    List<CourseVO> list();
}
