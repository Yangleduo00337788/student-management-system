package com.student.message.controller;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.common.core.base.Result;
import com.student.message.dto.SendMessageDTO;
import com.student.message.service.MessageService;
import com.student.message.vo.MessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "消息通知")
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @Operation(summary = "分页查询消息")
    @GetMapping("/page")
    public Result<PageResult<MessageVO>> page(PageParam pageParam) {
        return Result.success(messageService.page(pageParam));
    }

    @Operation(summary = "获取未读消息数")
    @GetMapping("/unread-count")
    public Result<Map<String, Long>> unreadCount() {
        return Result.success(messageService.getUnreadCount());
    }

    @Operation(summary = "标记已读")
    @PutMapping("/read/{id}")
    public Result<Void> markRead(@PathVariable Long id) {
        messageService.markRead(id);
        return Result.success();
    }

    @Operation(summary = "标记全部已读")
    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        messageService.markAllRead();
        return Result.success();
    }

    @Operation(summary = "发送消息")
    @PostMapping
    public Result<Void> sendMessage(@Valid @RequestBody SendMessageDTO dto) {
        messageService.sendMessage(dto.getReceiverId(), dto.getTitle(), dto.getContent(), dto.getMessageType());
        return Result.success();
    }

    @Operation(summary = "发送消息给全体用户")
    @PostMapping("/send-all")
    public Result<Void> sendAll(@Valid @RequestBody SendMessageDTO dto) {
        messageService.sendAll(dto.getTitle(), dto.getContent(), dto.getMessageType());
        return Result.success();
    }

    @Operation(summary = "删除消息")
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return Result.success();
    }
}
