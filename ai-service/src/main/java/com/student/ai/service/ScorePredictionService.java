package com.student.ai.service;

import com.student.ai.dto.ScorePredictionDTO;
import com.student.ai.vo.PredictionVO;

public interface ScorePredictionService {
    PredictionVO predict(ScorePredictionDTO dto);
}
