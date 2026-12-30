package com.board.post.domain;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 이미지 행은 만든 뒤 바뀌지 않아서 updated_at이 없다. 그래서 BaseTimeEntity 대신 created_at만 직접 둔다
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class PostImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 같은 post 모듈: 객체로 연결한다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    // S3 안의 위치 (예: posts/uuid.png)
    private String imageKey;

    // 사용자가 올린 파일 이름 (화면 표시용)
    private String originalName;

    // 글 안에서의 순서 (0부터)
    private int sortOrder;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public static PostImage create(Post post, String imageKey, String originalName, int sortOrder) {
        PostImage image = new PostImage();
        image.post = post;
        image.imageKey = imageKey;
        image.originalName = originalName;
        image.sortOrder = sortOrder;
        return image;
    }
}
