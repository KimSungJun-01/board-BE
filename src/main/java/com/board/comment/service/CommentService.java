package com.board.comment.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.comment.domain.Comment;
import com.board.comment.dto.CommentCreateRequest;
import com.board.comment.dto.CommentResponse;
import com.board.comment.exception.CommentErrorCode;
import com.board.comment.repository.CommentRepository;
import com.board.common.exception.BusinessException;
import com.board.common.exception.CommonErrorCode;
import com.board.member.MemberQueryApi;
import com.board.post.PostQueryApi;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostQueryApi postQueryApi;
    private final MemberQueryApi memberQueryApi;

    @Transactional
    public Long write(Long postId, Long memberId, CommentCreateRequest request) {
        if (!postQueryApi.exists(postId)) {
            throw new BusinessException(CommentErrorCode.POST_NOT_FOUND);
        }
        Comment parent = request.parentId() == null ? null : findParent(postId, request.parentId());
        Comment comment = Comment.create(postId, parent, memberId, request.content());
        return commentRepository.save(comment).getId();
    }

    // DB에서는 평평하게 한 번에 꺼내고, 코드에서 댓글 아래에 대댓글을 묶는다
    public List<CommentResponse> getComments(Long postId) {
        if (!postQueryApi.exists(postId)) {
            throw new BusinessException(CommentErrorCode.POST_NOT_FOUND);
        }
        List<Comment> comments = commentRepository.findByPostIdOrderByIdAsc(postId);

        // ① 살아 있는 대댓글을 부모 댓글 번호별로 모은다. 예: { 1 → [2, 5] }
        //    getParent()는 LAZY 프록시지만 getId()는 이미 알고 있어서 부모를 다시 조회하지 않는다
        Map<Long, List<CommentResponse>> repliesByParentId = new HashMap<>();
        for (Comment comment : comments) {
            if (comment.isReply() && !comment.isDeleted()) {
                repliesByParentId
                        .computeIfAbsent(comment.getParent().getId(), parentId -> new ArrayList<>())
                        .add(toResponse(comment, List.of()));
            }
        }

        // ② 댓글마다 대댓글을 붙인다. 삭제됐는데 대댓글도 없는 댓글은 뺀다
        List<CommentResponse> result = new ArrayList<>();
        for (Comment comment : comments) {
            if (comment.isReply()) {
                continue;
            }
            List<CommentResponse> replies = repliesByParentId.getOrDefault(comment.getId(), List.of());
            if (comment.isDeleted() && replies.isEmpty()) {
                continue;
            }
            result.add(toResponse(comment, replies));
        }
        return result;
    }

    @Transactional
    public void delete(Long commentId, Long memberId) {
        Comment comment = findOwnComment(commentId, memberId);
        comment.delete();
    }

    // 글이 삭제됐을 때: 그 글의 살아 있는 댓글·대댓글을 모두 삭제 처리한다 (변경 감지)
    // 이미 삭제된 댓글은 조회하지 않으므로 삭제 시각이 덮어써지지 않는다
    @Transactional
    public void deleteAllByPostId(Long postId) {
        commentRepository.findByPostIdAndDeletedAtIsNull(postId).forEach(Comment::delete);
    }

    // 댓글이 있는지(404) 먼저 보고, 그다음 내 댓글인지(403) 본다
    private Comment findOwnComment(Long commentId, Long memberId) {
        Comment comment = commentRepository.findByIdAndDeletedAtIsNull(commentId)
                .orElseThrow(() -> new BusinessException(CommentErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getMemberId().equals(memberId)) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
        return comment;
    }

    private CommentResponse toResponse(Comment comment, List<CommentResponse> replies) {
        return CommentResponse.of(comment, memberQueryApi.getNickname(comment.getMemberId()), replies);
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
