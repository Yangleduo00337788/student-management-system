package com.student.score.service.impl;

import cn.hutool.core.util.StrUtil;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.exception.BusinessException;
import com.student.score.dto.ScoreDTO;
import com.student.score.entity.ScoreInfo;
import com.student.score.mapper.ScoreInfoMapper;
import com.student.score.service.ScoreService;
import com.student.score.vo.ScoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final ScoreInfoMapper scoreInfoMapper;

    @Override
    public PageResult<ScoreVO> page(PageParam pageParam, ScoreDTO dto) {
        StringBuilder conditions = new StringBuilder();
        if (dto.getStudentId() != null) {
            conditions.append(" AND si.student_id = ").append(dto.getStudentId());
        }
        if (dto.getCourseId() != null) {
            conditions.append(" AND si.course_id = ").append(dto.getCourseId());
        }
        String cond = conditions.toString();
        String orderBy = " ORDER BY si.create_time DESC";
        String offset = " LIMIT " + ((pageParam.getPage() - 1) * pageParam.getPageSize()) + "," + pageParam.getPageSize();

        long total = scoreInfoMapper.selectScoreVOCount(cond.isEmpty() ? null : cond);
        List<ScoreVO> records = scoreInfoMapper.selectScoreVOList(cond + orderBy + offset);

        return PageResult.of(records, total, pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public ScoreVO getById(Long id) {
        ScoreVO vo = scoreInfoMapper.selectScoreVO(id);
        if (vo == null) throw BusinessException.notFound();
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScoreDTO dto) {
        ScoreInfo info = new ScoreInfo();
        info.setStudentId(dto.getStudentId());
        info.setCourseId(dto.getCourseId());
        info.setUsualScore(dto.getUsualScore());
        info.setMidtermScore(dto.getMidtermScore());
        info.setFinalScore(dto.getFinalScore());
        if (dto.getTotalScore() != null) {
            info.setTotalScore(dto.getTotalScore());
        } else {
            double usual = dto.getUsualScore() != null ? dto.getUsualScore().doubleValue() : 0;
            double midterm = dto.getMidtermScore() != null ? dto.getMidtermScore().doubleValue() : 0;
            double final_ = dto.getFinalScore() != null ? dto.getFinalScore().doubleValue() : 0;
            info.setTotalScore(BigDecimal.valueOf(usual * 0.2 + midterm * 0.3 + final_ * 0.5).setScale(1, RoundingMode.HALF_UP));
        }
        info.setComment(dto.getComment());
        info.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        info.setSelectionId(dto.getSelectionId() != null ? dto.getSelectionId() : 0L);
        info.setTeacherId(dto.getTeacherId() != null ? dto.getTeacherId() : 0L);
        info.setDeleted(0);
        scoreInfoMapper.insert(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScoreDTO dto) {
        ScoreInfo info = scoreInfoMapper.selectOneById(dto.getId());
        if (info == null) throw BusinessException.notFound();
        info.setUsualScore(dto.getUsualScore());
        info.setMidtermScore(dto.getMidtermScore());
        info.setFinalScore(dto.getFinalScore());
        if (dto.getTotalScore() != null) {
            info.setTotalScore(dto.getTotalScore());
        } else {
            double usual = dto.getUsualScore() != null ? dto.getUsualScore().doubleValue() : 0;
            double midterm = dto.getMidtermScore() != null ? dto.getMidtermScore().doubleValue() : 0;
            double final_ = dto.getFinalScore() != null ? dto.getFinalScore().doubleValue() : 0;
            info.setTotalScore(BigDecimal.valueOf(usual * 0.2 + midterm * 0.3 + final_ * 0.5).setScale(1, RoundingMode.HALF_UP));
        }
        info.setComment(dto.getComment());
        info.setStatus(dto.getStatus());
        if (dto.getTeacherId() != null) info.setTeacherId(dto.getTeacherId());
        scoreInfoMapper.update(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ScoreInfo info = scoreInfoMapper.selectOneById(id);
        if (info == null) throw BusinessException.notFound();
        scoreInfoMapper.deleteById(id);
    }
}
