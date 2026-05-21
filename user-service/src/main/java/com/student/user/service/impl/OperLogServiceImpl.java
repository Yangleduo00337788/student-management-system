package com.student.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.user.dto.OperLogDTO;
import com.student.user.entity.SysOperLog;
import com.student.user.mapper.SysOperLogMapper;
import com.student.user.service.OperLogService;
import com.student.user.vo.OperLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OperLogServiceImpl implements OperLogService {

    private final SysOperLogMapper sysOperLogMapper;

    @Override
    public PageResult<OperLogVO> page(PageParam pageParam, OperLogDTO dto) {
        QueryWrapper qw = new QueryWrapper();
        if (StrUtil.isNotBlank(dto.getModule())) {
            qw.and("module LIKE ?", "%" + dto.getModule() + "%");
        }
        if (StrUtil.isNotBlank(dto.getOperation())) {
            qw.and("operation LIKE ?", "%" + dto.getOperation() + "%");
        }
        if (StrUtil.isNotBlank(dto.getUsername())) {
            qw.and("username LIKE ?", "%" + dto.getUsername() + "%");
        }
        if (dto.getStatus() != null) {
            qw.and("status = ?", dto.getStatus());
        }
        qw.orderBy("create_time", false);

        Page<SysOperLog> page = sysOperLogMapper.paginate(pageParam.getPage(), pageParam.getPageSize(), qw);
        List<OperLogVO> voList = new ArrayList<>();
        for (SysOperLog log : page.getRecords()) {
            OperLogVO vo = new OperLogVO();
            vo.setId(log.getId());
            vo.setUserId(log.getUserId());
            vo.setUsername(log.getUsername());
            vo.setModule(log.getModule());
            vo.setOperation(log.getOperation());
            vo.setRequestMethod(log.getRequestMethod());
            vo.setRequestUrl(log.getRequestUrl());
            vo.setRequestParams(log.getRequestParams());
            vo.setResponseData(log.getResponseData());
            vo.setIp(log.getIp());
            vo.setDuration(log.getDuration());
            vo.setStatus(log.getStatus());
            vo.setErrorMsg(log.getErrorMsg());
            vo.setCreateTime(log.getCreateTime());
            voList.add(vo);
        }
        return PageResult.of(voList, page.getTotalRow(), pageParam.getPage(), pageParam.getPageSize());
    }
}
