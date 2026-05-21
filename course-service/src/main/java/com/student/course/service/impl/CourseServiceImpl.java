package com.student.course.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.course.dto.CourseDTO;
import com.student.course.entity.CourseInfo;
import com.student.course.mapper.CourseInfoMapper;
import com.student.course.service.CourseService;
import com.student.course.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseInfoMapper courseInfoMapper;

    @Override
    public PageResult<CourseVO> page(PageParam pageParam, CourseDTO dto) {
        StringBuilder conditions = new StringBuilder();
        if (StrUtil.isNotBlank(dto.getCourseName())) {
            conditions.append(" AND ci.course_name LIKE '%").append(dto.getCourseName()).append("%'");
        }
        if (StrUtil.isNotBlank(dto.getCourseCode())) {
            conditions.append(" AND ci.course_code = '").append(dto.getCourseCode()).append("'");
        }
        String cond = conditions.toString();
        String orderBy = " ORDER BY ci.create_time DESC";
        String offset = " LIMIT " + ((pageParam.getPage() - 1) * pageParam.getPageSize()) + "," + pageParam.getPageSize();

        long total = courseInfoMapper.selectCourseVOCount(cond.isEmpty() ? null : cond);
        List<CourseVO> records = courseInfoMapper.selectCourseVOList(cond + orderBy + offset);

        return PageResult.of(records, total, pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public CourseVO getById(Long id) {
        CourseVO vo = courseInfoMapper.selectCourseVO(id);
        if (vo == null) throw BusinessException.notFound();
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(CourseDTO dto) {
        CourseInfo info = new CourseInfo();
        info.setCourseName(dto.getCourseName());
        info.setCourseCode(dto.getCourseCode());
        info.setTeacherId(dto.getTeacherId());
        info.setCredit(dto.getCredit());
        info.setSemester(dto.getSemester());
        info.setMaxStudent(dto.getMaxStudent());
        info.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        info.setCategoryId(dto.getCategoryId());
        info.setTotalHours(dto.getTotalHours());
        info.setWeekDay(dto.getWeekDay());
        info.setStartSection(dto.getStartSection());
        info.setEndSection(dto.getEndSection());
        info.setClassroom(dto.getClassroom());
        info.setExamType(dto.getExamType());
        info.setDescription(dto.getDescription());
        info.setDeleted(0);
        courseInfoMapper.insert(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CourseDTO dto) {
        CourseInfo info = courseInfoMapper.selectOneById(dto.getId());
        if (info == null) throw BusinessException.notFound();
        info.setCourseName(dto.getCourseName());
        info.setCourseCode(dto.getCourseCode());
        info.setTeacherId(dto.getTeacherId());
        info.setCredit(dto.getCredit());
        info.setSemester(dto.getSemester());
        info.setMaxStudent(dto.getMaxStudent());
        info.setStatus(dto.getStatus());
        info.setCategoryId(dto.getCategoryId());
        info.setTotalHours(dto.getTotalHours());
        info.setWeekDay(dto.getWeekDay());
        info.setStartSection(dto.getStartSection());
        info.setEndSection(dto.getEndSection());
        info.setClassroom(dto.getClassroom());
        info.setExamType(dto.getExamType());
        info.setDescription(dto.getDescription());
        courseInfoMapper.update(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CourseInfo info = courseInfoMapper.selectOneById(id);
        if (info == null) throw BusinessException.notFound();
        courseInfoMapper.deleteById(id);
    }

    @Override
    public List<CourseVO> list() {
        return courseInfoMapper.selectCourseVOList(null);
    }
}
