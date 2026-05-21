package com.student.ai.controller;

import com.student.ai.dto.*;
import com.student.ai.service.*;
import com.student.ai.vo.*;
import com.student.common.core.base.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AI智能中心")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiChatService aiChatService;
    private final ScorePredictionService scorePredictionService;
    private final AiCommentService aiCommentService;
    private final RiskWarningService riskWarningService;
    private final LearningAnalysisService learningAnalysisService;
    private final ScheduleAdviceService scheduleAdviceService;

    @Operation(summary = "AI智能问答")
    @PostMapping("/chat")
    public Result<ChatVO> chat(@Valid @RequestBody ChatDTO dto) {
        return Result.success(aiChatService.chat(dto));
    }

    @Operation(summary = "AI成绩预测")
    @PostMapping("/predict")
    public Result<PredictionVO> predict(@Valid @RequestBody ScorePredictionDTO dto) {
        return Result.success(scorePredictionService.predict(dto));
    }

    @Operation(summary = "AI自动生成评语")
    @PostMapping("/comment")
    public Result<CommentVO> generateComment(@Valid @RequestBody CommentDTO dto) {
        return Result.success(aiCommentService.generateComment(dto));
    }

    @Operation(summary = "AI风险预警检测")
    @PostMapping("/risk-warning")
    public Result<RiskWarningVO> checkRiskWarning(@RequestBody RiskWarningDTO dto) {
        return Result.success(riskWarningService.checkWarnings(dto));
    }

    @Operation(summary = "AI学习分析")
    @PostMapping("/analysis")
    public Result<AnalysisVO> analyze(@Valid @RequestBody AnalysisDTO dto) {
        return Result.success(learningAnalysisService.analyze(dto));
    }

    @Operation(summary = "AI智能排课")
    @PostMapping("/schedule")
    public Result<ScheduleVO> schedule(@RequestBody ScheduleDTO dto) {
        return Result.success(scheduleAdviceService.generateAdvice(dto));
    }

    @Operation(summary = "查询历史对话")
    @GetMapping("/history/{sessionId}")
    public Result<List<ChatHistoryVO>> history(@PathVariable String sessionId) {
        return Result.success(aiChatService.getHistory(sessionId));
    }
}
