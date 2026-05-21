package com.student.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.user.dto.NoticeDTO;
import com.student.user.entity.SysNotice;
import com.student.user.entity.SysUser;
import com.student.user.mapper.SysNoticeMapper;
import com.student.user.mapper.SysUserMapper;
import com.student.user.service.NoticeService;
import com.student.user.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final SysNoticeMapper sysNoticeMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public PageResult<NoticeVO> page(PageParam pageParam, NoticeDTO dto) {
        QueryWrapper qw = new QueryWrapper();
        if (StrUtil.isNotBlank(dto.getTitle())) {
            qw.and("title LIKE ?", "%" + dto.getTitle() + "%");
        }
        if (dto.getType() != null) {
            qw.and("type = ?", dto.getType());
        }
        if (dto.getStatus() != null) {
            qw.and("status = ?", dto.getStatus());
        }
        qw.orderBy("create_time", false);

        long total = sysNoticeMapper.selectCountByQuery(qw);
        List<SysNotice> records = sysNoticeMapper.paginate(pageParam.getPage(), pageParam.getPageSize(), qw).getRecords();
        List<NoticeVO> voList = new ArrayList<>();
        for (SysNotice n : records) {
            NoticeVO vo = new NoticeVO();
            vo.setId(n.getId());
            vo.setTitle(n.getTitle());
            vo.setContent(n.getContent());
            vo.setType(n.getType());
            vo.setPriority(n.getPriority());
            vo.setPublisherId(n.getPublisherId());
            vo.setStatus(n.getStatus());
            vo.setTargetType(n.getTargetType());
            vo.setPublishTime(n.getPublishTime());
            vo.setCreateTime(n.getCreateTime());
            vo.setUpdateTime(n.getUpdateTime());
            if (n.getPublisherId() != null) {
                SysUser u = sysUserMapper.selectOneById(n.getPublisherId());
                if (u != null) vo.setPublisherName(u.getRealName());
            }
            voList.add(vo);
        }
        return PageResult.of(voList, total, pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public NoticeVO getById(Long id) {
        SysNotice n = sysNoticeMapper.selectOneById(id);
        if (n == null) throw BusinessException.notFound();
        NoticeVO vo = new NoticeVO();
        vo.setId(n.getId());
        vo.setTitle(n.getTitle());
        vo.setContent(n.getContent());
        vo.setType(n.getType());
        vo.setPriority(n.getPriority());
        vo.setPublisherId(n.getPublisherId());
        vo.setStatus(n.getStatus());
        vo.setTargetType(n.getTargetType());
        vo.setPublishTime(n.getPublishTime());
        vo.setCreateTime(n.getCreateTime());
        vo.setUpdateTime(n.getUpdateTime());
        if (n.getPublisherId() != null) {
            SysUser u = sysUserMapper.selectOneById(n.getPublisherId());
            if (u != null) vo.setPublisherName(u.getRealName());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(NoticeDTO dto) {
        SysNotice n = new SysNotice();
        n.setTitle(dto.getTitle());
        n.setContent(dto.getContent());
        n.setType(dto.getType() != null ? dto.getType() : "notice");
        n.setPriority(dto.getPriority() != null ? dto.getPriority() : 0);
        n.setPublisherId(dto.getPublisherId());
        n.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        n.setTargetType(dto.getTargetType() != null ? dto.getTargetType() : "all");
        n.setDeleted(0);
        if (n.getStatus() == 1) {
            n.setPublishTime(LocalDateTime.now());
        }
        sysNoticeMapper.insert(n);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(NoticeDTO dto) {
        SysNotice n = sysNoticeMapper.selectOneById(dto.getId());
        if (n == null) throw BusinessException.notFound();
        n.setTitle(dto.getTitle());
        n.setContent(dto.getContent());
        n.setType(dto.getType());
        n.setPriority(dto.getPriority());
        n.setStatus(dto.getStatus());
        n.setTargetType(dto.getTargetType());
        if (dto.getStatus() != null && dto.getStatus() == 1 && n.getPublishTime() == null) {
            n.setPublishTime(LocalDateTime.now());
        }
        sysNoticeMapper.update(n);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysNotice n = sysNoticeMapper.selectOneById(id);
        if (n == null) throw BusinessException.notFound();
        sysNoticeMapper.deleteById(id);
    }
}
