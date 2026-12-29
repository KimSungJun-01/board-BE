package com.board.comment.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.comment.domain.Comment;
import com.board.comment.dto.CommentCreateRequest;
import com.board.comment.exception.CommentErrorCode;
import com.board.comment.repository.CommentRepository;
import com.board.common.exception.BusinessException;
import com.board.post.PostQueryApi;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostQueryApi postQueryApi;

    @Transactional
    public Long write(Long postId, Long memberId, CommentCreateRequest request) {
        if (!postQueryApi.exists(postId)) {
            throw new BusinessException(CommentErrorCode.POST_NOT_FOUND);
        }
        Comment parent = request.parentId() == null ? null : findParent(postId, request.parentId());
        Comment comment = Comment.create(postId, parent, memberId, request.content());
        return commentRepository.save(comment).getId();
    }

    // 대댓글을 달 부모 댓글: 이 글의 삭제되지 않은 댓글이어야 하고, 대댓글이면 안 된다
    private Comment findParent(Long postId, Long parentId) {
        Comment parent = commentRepository.findByIdAndDeletedAtIsNull(parentId)
                .filter(comment -> comment.getPostId().equals(postId))
                .orElseThrow(() -> new BusinessException(CommentErrorCode.COMMENT_NOT_FOUND));
        if (parent.isReply()) {
            throw new BusinessException(CommentErrorCode.REPLY_DEPTH_EXCEEDED);
        }
        return parent;
    }
}
