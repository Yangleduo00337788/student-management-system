package com.student.ai.service;

import com.student.ai.dto.CommentDTO;
import com.student.ai.vo.CommentVO;

public interface AiCommentService {
    CommentVO generateComment(CommentDTO dto);
}
