package com.student.ai.service;

import com.student.ai.dto.AnalysisDTO;
import com.student.ai.vo.AnalysisVO;

public interface LearningAnalysisService {
    AnalysisVO analyze(AnalysisDTO dto);
}
