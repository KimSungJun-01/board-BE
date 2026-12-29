package com.board.comment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.board.comment.domain.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Optional<Comment> findByIdAndDeletedAtIsNull(Long id);

    // 이 글의 댓글·대댓글 전부, 등록순. 삭제된 것도 포함한다 (빼는 건 서비스에서)
    List<Comment> findByPostIdOrderByIdAsc(Long postId);

    // 글 삭제 이벤트: 이 글의 살아 있는 댓글·대댓글
    List<Comment> findByPostIdAndDeletedAtIsNull(Long postId);
}
