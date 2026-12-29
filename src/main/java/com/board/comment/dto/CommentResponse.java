package com.board.comment.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.board.comment.domain.Comment;

// 댓글과 대댓글이 같은 모양을 쓴다. 대댓글의 replies는 항상 빈 목록
public record CommentResponse(
        Long id,
        Long postId,
        Long parentId,
        Long memberId,
        String authorNickname,
        String content,
        boolean deleted,
        LocalDateTime createdAt,
        List<CommentResponse> replies
) {

    public static CommentResponse of(Comment comment, String authorNickname, List<CommentResponse> replies) {
        return new CommentResponse(
                comment.getId(),
                comment.getPostId(),
                comment.isReply() ? comment.getParent().getId() : null,
                comment.getMemberId(),
                authorNickname,
                // 삭제된 댓글은 내용을 내려주지 않는다 (화면에 "삭제된 댓글입니다.")
                comment.isDeleted() ? "" : comment.getContent(),
                comment.isDeleted(),
                comment.getCreatedAt(),
                replies);
    }
}
