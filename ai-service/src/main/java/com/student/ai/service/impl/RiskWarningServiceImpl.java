package com.student.ai.service.impl;

import com.student.ai.dto.RiskWarningDTO;
import com.student.ai.mapper.RiskWarningMapper;
import com.student.ai.service.RiskWarningService;
import com.student.ai.vo.RiskWarningVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskWarningServiceImpl implements RiskWarningService {

    private final RiskWarningMapper riskWarningMapper;

    @Override
    public RiskWarningVO checkWarnings(RiskWarningDTO dto) {
        List<Map<String, Object>> riskData;
        if (dto.getStudentId() != null) {
            riskData = riskWarningMapper.selectStudentRiskData(dto.getStudentId());
        } else if (dto.getClassId() != null) {
            riskData = riskWarningMapper.selectClassRiskData(dto.getClassId());
        } else {
            riskData = riskWarningMapper.selectAllRiskData();
        }

        RiskWarningVO result = new RiskWarningVO();
        List<RiskWarningVO.RiskItem> items = new ArrayList<>();

        for (Map<String, Object> row : riskData) {
            RiskWarningVO.RiskItem item = analyzeRisk(row);
            if (item != null) {
                items.add(item);
            }
        }

        result.setTotalRisks(items.size());
        result.setHighRiskCount((int) items.stream().filter(i -> "high".equals(i.getRiskLevel())).count());
        result.setMediumRiskCount((int) items.stream().filter(i -> "medium".equals(i.getRiskLevel())).count());
        result.setLowRiskCount((int) items.stream().filter(i -> "low".equals(i.getRiskLevel())).count());
        result.setRiskItems(items);
        return result;
    }

    private RiskWarningVO.RiskItem analyzeRisk(Map<String, Object> data) {
        RiskWarningVO.RiskItem item = new RiskWarningVO.RiskItem();
        item.setStudentId(toLong(data.get("student_id")));
        item.setStudentName((String) data.getOrDefault("student_name", ""));
        item.setClassName((String) data.getOrDefault("class_name", ""));

        BigDecimal avgScore = toBigDecimal(data.get("avg_score"));
        BigDecimal attendance = toBigDecimal(data.get("attendance_rate"));
        Long absenceCount = toLong(data.get("absence_count"));

        if (avgScore.compareTo(BigDecimal.valueOf(60)) < 0) {
            item.setRiskType("挂科风险");
            item.setRiskLevel("high");
            item.setDescription(String.format("平均分%.1f，低于及格线", avgScore));
            item.setSuggestion("建议安排课后辅导，重点关注该生学习情况");
        } else if (avgScore.compareTo(BigDecimal.valueOf(70)) < 0) {
            item.setRiskType("成绩偏低");
            item.setRiskLevel("medium");
            item.setDescription(String.format("平均分%.1f，成绩偏低", avgScore));
            item.setSuggestion("建议与学生沟通，了解学习困难");
        } else if (attendance.compareTo(BigDecimal.valueOf(80)) < 0) {
            item.setRiskType("出勤预警");
            item.setRiskLevel("high");
            item.setDescription(String.format("出勤率%.1f%%，低于80%%", attendance));
            item.setSuggestion("联系家长了解缺勤原因");
        } else if (absenceCount != null && absenceCount > 5) {
            item.setRiskType("长期缺勤");
            item.setRiskLevel("medium");
            item.setDescription(String.format("缺勤%d次", absenceCount));
            item.setSuggestion("进行考勤约谈");
        } else {
            return null;
        }

        return item;
    }

    private Long toLong(Object val) {
        if (val == null) return 0L;
        if (val instanceof BigDecimal bd) return bd.longValue();
        if (val instanceof Long l) return l;
        if (val instanceof Integer i) return i.longValue();
        try { return Long.parseLong(val.toString()); } catch (Exception e) { return 0L; }
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        try { return new BigDecimal(val.toString()); } catch (Exception e) { return BigDecimal.ZERO; }
    }
}
