package com.student.user.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.user.dto.StudentDTO;
import com.student.user.entity.StudentInfo;
import com.student.user.mapper.StudentInfoMapper;
import com.student.user.service.StudentService;
import com.student.user.vo.StudentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentInfoMapper studentInfoMapper;
    private final com.student.user.mapper.SysUserMapper userMapper;

    @Override
    public PageResult<StudentVO> page(PageParam pageParam, StudentDTO dto) {
        StringBuilder conditions = new StringBuilder();
        if (StrUtil.isNotBlank(dto.getRealName())) {
            conditions.append(" AND su.real_name LIKE '%").append(dto.getRealName()).append("%'");
        }
        if (StrUtil.isNotBlank(dto.getStudentNo())) {
            conditions.append(" AND si.student_no = '").append(dto.getStudentNo()).append("'");
        }
        if (dto.getClassId() != null) {
            conditions.append(" AND si.class_id = ").append(dto.getClassId());
        }
        String cond = conditions.toString();
        String offset = " LIMIT " + ((pageParam.getPage() - 1) * pageParam.getPageSize()) + "," + pageParam.getPageSize();

        long total = studentInfoMapper.selectStudentVOCount(cond.isEmpty() ? null : cond);
        List<StudentVO> records = studentInfoMapper.selectStudentVOList(cond + offset);

        return PageResult.of(records, total, pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public StudentVO getById(Long id) {
        StudentVO vo = studentInfoMapper.selectStudentVO(id);
        if (vo == null) throw BusinessException.notFound();
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(StudentDTO dto) {
        com.student.user.entity.SysUser existingUser = userMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .eq("username", dto.getUsername()));
        if (existingUser != null) {
            throw new BusinessException(400, "用户名 '" + dto.getUsername() + "' 已存在");
        }
        com.student.user.entity.SysUser user = new com.student.user.entity.SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setUserType(1);
        user.setStatus(1);
        user.setDeleted(0);
        userMapper.insert(user);

        StudentInfo info = new StudentInfo();
        info.setUserId(user.getId());
        info.setStudentNo(dto.getStudentNo());
        info.setClassId(dto.getClassId());
        info.setGrade(dto.getGrade());
        info.setMajor(dto.getMajor());
        info.setEnrollmentYear(dto.getEnrollmentYear());
        info.setIdCard(dto.getIdCard());
        info.setBirthDate(dto.getBirthDate());
        info.setAddress(dto.getAddress());
        info.setParentName(dto.getParentName());
        info.setParentPhone(dto.getParentPhone());
        info.setDeleted(0);
        studentInfoMapper.insert(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(StudentDTO dto) {
        StudentInfo info = studentInfoMapper.selectOneById(dto.getId());
        if (info == null) throw BusinessException.notFound();
        com.student.user.entity.SysUser user = userMapper.selectOneById(info.getUserId());
        if (user != null) {
            user.setRealName(dto.getRealName());
            user.setEmail(dto.getEmail());
            user.setPhone(dto.getPhone());
            user.setGender(dto.getGender());
            userMapper.update(user);
        }
        info.setStudentNo(dto.getStudentNo());
        info.setClassId(dto.getClassId());
        info.setGrade(dto.getGrade());
        info.setMajor(dto.getMajor());
        info.setEnrollmentYear(dto.getEnrollmentYear());
        info.setIdCard(dto.getIdCard());
        info.setBirthDate(dto.getBirthDate());
        info.setAddress(dto.getAddress());
        info.setParentName(dto.getParentName());
        info.setParentPhone(dto.getParentPhone());
        studentInfoMapper.update(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        StudentInfo info = studentInfoMapper.selectOneById(id);
        if (info == null) throw BusinessException.notFound();
        studentInfoMapper.deleteById(id);
        if (info.getUserId() != null) {
            userMapper.deleteById(info.getUserId());
        }
    }

    @Override
    public List<StudentVO> list(StudentDTO dto) {
        String cond = "";
        if (StrUtil.isNotBlank(dto.getRealName())) {
            cond = " AND su.real_name LIKE '%" + dto.getRealName() + "%'";
        }
        return studentInfoMapper.selectStudentVOList(cond + " ORDER BY si.create_time DESC");
    }
}
