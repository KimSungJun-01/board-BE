package com.board.comment.domain;

import java.time.LocalDateTime;

import com.board.common.entity.BaseTimeEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 다른 post 모듈: 번호만 저장한다
    private Long postId;

    // 같은 comment 모듈: 객체로 연결한다. 댓글이면 null, 대댓글이면 부모 댓글
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Comment parent;

    // 다른 member 모듈: 번호만 저장한다
    private Long memberId;

    private String content;

    private LocalDateTime deletedAt;

    public static Comment create(Long postId, Comment parent, Long memberId, String content) {
        Comment comment = new Comment();
        comment.postId = postId;
        comment.parent = parent;
        comment.memberId = memberId;
        comment.content = content;
        return comment;
    }

    // 부모가 있으면 대댓글이다
    public boolean isReply() {
        return parent != null;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    // 행을 지우지 않고 삭제 시각만 기록한다 (soft delete). 대댓글은 건드리지 않는다
    public void delete() {
        this.deletedAt = LocalDateTime.now();
    }
}
