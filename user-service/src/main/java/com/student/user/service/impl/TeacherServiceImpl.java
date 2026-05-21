package com.student.user.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.util.StrUtil;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.user.dto.TeacherDTO;
import com.student.user.entity.SysUser;
import com.student.user.entity.TeacherInfo;
import com.student.user.mapper.SysUserMapper;
import com.student.user.mapper.TeacherInfoMapper;
import com.student.user.service.TeacherService;
import com.student.user.vo.TeacherVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherInfoMapper teacherInfoMapper;
    private final SysUserMapper userMapper;

    @Override
    public PageResult<TeacherVO> page(PageParam pageParam, TeacherDTO dto) {
        StringBuilder conditions = new StringBuilder();
        if (StrUtil.isNotBlank(dto.getRealName())) {
            conditions.append(" AND su.real_name LIKE '%").append(dto.getRealName()).append("%'");
        }
        if (StrUtil.isNotBlank(dto.getTeacherNo())) {
            conditions.append(" AND ti.teacher_no = '").append(dto.getTeacherNo()).append("'");
        }
        String cond = conditions.toString();
        String offset = " LIMIT " + ((pageParam.getPage() - 1) * pageParam.getPageSize()) + "," + pageParam.getPageSize();

        long total = teacherInfoMapper.selectTeacherVOCount(cond.isEmpty() ? null : cond);
        List<TeacherVO> records = teacherInfoMapper.selectTeacherVOList(cond + offset);

        return PageResult.of(records, total, pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public TeacherVO getById(Long id) {
        TeacherVO vo = teacherInfoMapper.selectTeacherVO(id);
        if (vo == null) throw BusinessException.notFound();
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TeacherDTO dto) {
        SysUser existingUser = userMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .eq("username", dto.getUsername()));
        if (existingUser != null) {
            throw new BusinessException(400, "用户名 '" + dto.getUsername() + "' 已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setUserType(2);
        user.setStatus(1);
        user.setDeleted(0);
        userMapper.insert(user);

        TeacherInfo info = new TeacherInfo();
        info.setUserId(user.getId());
        info.setTeacherNo(dto.getTeacherNo());
        info.setDepartment(dto.getDepartment());
        info.setTitle(dto.getTitle());
        info.setDegree(dto.getDegree());
        info.setSpecialty(dto.getSpecialty());
        info.setDeleted(0);
        teacherInfoMapper.insert(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TeacherDTO dto) {
        TeacherInfo info = teacherInfoMapper.selectOneById(dto.getId());
        if (info == null) throw BusinessException.notFound();
        SysUser user = userMapper.selectOneById(info.getUserId());
        if (user != null) {
            user.setRealName(dto.getRealName());
            user.setEmail(dto.getEmail());
            user.setPhone(dto.getPhone());
            user.setGender(dto.getGender());
            userMapper.update(user);
        }
        info.setTeacherNo(dto.getTeacherNo());
        info.setDepartment(dto.getDepartment());
        info.setTitle(dto.getTitle());
        info.setDegree(dto.getDegree());
        info.setSpecialty(dto.getSpecialty());
        teacherInfoMapper.update(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        TeacherInfo info = teacherInfoMapper.selectOneById(id);
        if (info == null) throw BusinessException.notFound();
        teacherInfoMapper.deleteById(id);
        if (info.getUserId() != null) {
            userMapper.deleteById(info.getUserId());
        }
    }
}
