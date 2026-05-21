package com.student.ai.service;

import com.student.ai.dto.ScheduleDTO;
import com.student.ai.vo.ScheduleVO;

public interface ScheduleAdviceService {
    ScheduleVO generateAdvice(ScheduleDTO dto);
}
