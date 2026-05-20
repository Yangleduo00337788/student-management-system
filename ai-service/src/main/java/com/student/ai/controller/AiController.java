package com.student.ai.controller;

import com.student.ai.dto.ChatDTO;
import com.student.ai.dto.CommentDTO;
import com.student.ai.dto.RiskWarningDTO;
import com.student.ai.dto.ScorePredictionDTO;
import com.student.ai.service.AiChatService;
import com.student.ai.service.AiCommentService;
import com.student.ai.service.RiskWarningService;
import com.student.ai.service.ScorePredictionService;
import com.student.ai.vo.ChatVO;
import com.student.ai.vo.CommentVO;
import com.student.ai.vo.PredictionVO;
import com.student.ai.vo.RiskWarningVO;
import com.student.common.core.base.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "AI智能中心")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiChatService aiChatService;
    private final ScorePredictionService scorePredictionService;
    private final AiCommentService aiCommentService;
    private final RiskWarningService riskWarningService;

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

    @Operation(summary = "查询历史对话")
    @GetMapping("/history/{sessionId}")
    public Result<java.util.List<com.student.ai.vo.ChatHistoryVO>> history(@PathVariable String sessionId) {
        return Result.success(aiChatService.getHistory(sessionId));
    }
}
