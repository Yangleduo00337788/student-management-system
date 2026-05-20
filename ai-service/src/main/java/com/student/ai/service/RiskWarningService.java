package com.student.ai.service;

import com.student.ai.dto.RiskWarningDTO;
import com.student.ai.vo.RiskWarningVO;

public interface RiskWarningService {
    RiskWarningVO checkWarnings(RiskWarningDTO dto);
}
