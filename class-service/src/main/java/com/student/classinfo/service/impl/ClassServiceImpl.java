package com.student.classinfo.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.classinfo.dto.ClassDTO;
import com.student.classinfo.entity.ClassInfo;
import com.student.classinfo.mapper.ClassInfoMapper;
import com.student.classinfo.service.ClassService;
import com.student.classinfo.vo.ClassVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassInfoMapper classInfoMapper;

    @Override
    public PageResult<ClassVO> page(PageParam pageParam, ClassDTO dto) {
        StringBuilder conditions = new StringBuilder();
        if (StrUtil.isNotBlank(dto.getClassName())) {
            conditions.append(" AND ci.class_name LIKE '%").append(dto.getClassName()).append("%'");
        }
        if (StrUtil.isNotBlank(dto.getGrade())) {
            conditions.append(" AND ci.grade = '").append(dto.getGrade()).append("'");
        }
        String cond = conditions.toString();
        String orderBy = " ORDER BY ci.create_time DESC";
        String offset = " LIMIT " + ((pageParam.getPage() - 1) * pageParam.getPageSize()) + "," + pageParam.getPageSize();

        long total = classInfoMapper.selectClassVOCount(cond.isEmpty() ? null : cond);
        List<ClassVO> records = classInfoMapper.selectClassVOList(cond + orderBy + offset);

        return PageResult.of(records, total, pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public ClassVO getById(Long id) {
        ClassVO vo = classInfoMapper.selectClassVO(id);
        if (vo == null) throw BusinessException.notFound();
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ClassDTO dto) {
        ClassInfo info = new ClassInfo();
        info.setClassName(dto.getClassName());
        info.setGrade(dto.getGrade());
        info.setMajor(dto.getMajor());
        info.setDepartment(dto.getDepartment());
        info.setHeadTeacherId(dto.getHeadTeacherId());
        info.setMaxStudent(dto.getMaxStudent() != null ? dto.getMaxStudent() : 50);
        info.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        info.setEnrollmentYear(dto.getEnrollmentYear());
        info.setStudentCount(0);
        info.setDeleted(0);
        classInfoMapper.insert(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ClassDTO dto) {
        ClassInfo info = classInfoMapper.selectOneById(dto.getId());
        if (info == null) throw BusinessException.notFound();
        info.setClassName(dto.getClassName());
        info.setGrade(dto.getGrade());
        info.setMajor(dto.getMajor());
        info.setDepartment(dto.getDepartment());
        info.setHeadTeacherId(dto.getHeadTeacherId());
        info.setMaxStudent(dto.getMaxStudent());
        info.setStatus(dto.getStatus());
        info.setEnrollmentYear(dto.getEnrollmentYear());
        classInfoMapper.update(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ClassInfo info = classInfoMapper.selectOneById(id);
        if (info == null) throw BusinessException.notFound();
        classInfoMapper.deleteById(id);
    }
}
