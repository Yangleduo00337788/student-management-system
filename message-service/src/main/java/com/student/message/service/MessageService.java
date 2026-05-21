package com.student.message.service;

import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.message.vo.MessageVO;

import java.util.Map;

public interface MessageService {
    PageResult<MessageVO> page(PageParam pageParam);
    Map<String, Long> getUnreadCount();
    void markRead(Long id);
    void markAllRead();
    void sendMessage(Long receiverId, String title, String content, String messageType);
    void sendAll(String title, String content, String messageType);
    void deleteMessage(Long id);
}
