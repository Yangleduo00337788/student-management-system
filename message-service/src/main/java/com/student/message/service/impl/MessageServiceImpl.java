package com.student.message.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.student.common.core.base.PageParam;
import com.student.common.core.base.PageResult;
import com.student.message.entity.SysMessage;
import com.student.message.mapper.SysMessageMapper;
import com.student.message.service.MessageService;
import com.student.message.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final SysMessageMapper sysMessageMapper;

    private Long getCurrentUserId() {
        return StpUtil.getLoginIdAsLong();
    }

    @Override
    public PageResult<MessageVO> page(PageParam pageParam) {
        Long userId = getCurrentUserId();
        QueryWrapper qw = QueryWrapper.create()
                .where(SysMessage::getReceiverId).eq(userId)
                .and(SysMessage::getDeleted).eq(0)
                .orderBy(SysMessage::getCreateTime, false);
        Page<SysMessage> paginate = sysMessageMapper.paginate(pageParam.getPage(), pageParam.getPageSize(), qw);
        List<MessageVO> records = paginate.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(records, paginate.getTotalRow(), pageParam.getPage(), pageParam.getPageSize());
    }

    @Override
    public Map<String, Long> getUnreadCount() {
        Long userId = getCurrentUserId();
        long total = sysMessageMapper.selectCountByQuery(
                QueryWrapper.create()
                        .where(SysMessage::getReceiverId).eq(userId)
                        .and(SysMessage::getIsRead).eq(0)
                        .and(SysMessage::getDeleted).eq(0));
        Map<String, Long> result = new HashMap<>();
        result.put("unreadCount", total);
        return result;
    }

    @Override
    public void markRead(Long id) {
        SysMessage msg = sysMessageMapper.selectOneById(id);
        if (msg != null && msg.getReceiverId().equals(getCurrentUserId())) {
            msg.setIsRead(1);
            msg.setReadTime(LocalDateTime.now());
            sysMessageMapper.update(msg);
        }
    }

    @Override
    public void markAllRead() {
        Long userId = getCurrentUserId();
        SysMessage msg = new SysMessage();
        msg.setIsRead(1);
        msg.setReadTime(LocalDateTime.now());
        sysMessageMapper.updateByQuery(msg,
                QueryWrapper.create()
                        .where(SysMessage::getReceiverId).eq(userId)
                        .and(SysMessage::getIsRead).eq(0)
                        .and(SysMessage::getDeleted).eq(0));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAll(String title, String content, String messageType) {
        List<Long> userIds = sysMessageMapper.selectAllUserIds();
        Long senderId = getCurrentUserId();
        for (Long userId : userIds) {
            if (userId.equals(senderId)) continue;
            SysMessage msg = new SysMessage();
            msg.setSenderId(senderId);
            msg.setReceiverId(userId);
            msg.setTitle(title);
            msg.setContent(content);
            msg.setMessageType(messageType);
            msg.setIsRead(0);
            msg.setDeleted(0);
            sysMessageMapper.insert(msg);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(Long receiverId, String title, String content, String messageType) {
        SysMessage msg = new SysMessage();
        msg.setSenderId(getCurrentUserId());
        msg.setReceiverId(receiverId);
        msg.setTitle(title);
        msg.setContent(content);
        msg.setMessageType(messageType);
        msg.setIsRead(0);
        msg.setDeleted(0);
        sysMessageMapper.insert(msg);
    }

    @Override
    public void deleteMessage(Long id) {
        SysMessage msg = sysMessageMapper.selectOneById(id);
        if (msg != null && msg.getReceiverId().equals(getCurrentUserId())) {
            sysMessageMapper.deleteById(id);
        }
    }

    private MessageVO toVO(SysMessage entity) {
        MessageVO vo = new MessageVO();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setContent(entity.getContent());
        vo.setMessageType(entity.getMessageType());
        vo.setIsRead(entity.getIsRead());
        vo.setReadTime(entity.getReadTime());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
