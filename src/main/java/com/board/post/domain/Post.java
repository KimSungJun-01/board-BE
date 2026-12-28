package com.board.post.domain;

import java.time.LocalDateTime;

import com.board.common.entity.BaseTimeEntity;

import jakarta.persistence.Column;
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
public class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 같은 post 모듈: 객체로 연결한다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gallery_id")
    private Gallery gallery;

    // 다른 member 모듈: 번호만 저장한다
    private Long memberId;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private int viewCount;

    private LocalDateTime deletedAt;

    public static Post create(Gallery gallery, Long memberId, String title, String content) {
        Post post = new Post();
        post.gallery = gallery;
        post.memberId = memberId;
        post.title = title;
        post.content = content;
        return post;
    }

    // save()를 부르지 않아도 트랜잭션이 끝날 때 JPA가 바뀐 값을 UPDATE한다 (변경 감지)
    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    // 행을 지우지 않고 삭제 시각만 기록한다 (soft delete)
    public void delete() {
        this.deletedAt = LocalDateTime.now();
    }
}
