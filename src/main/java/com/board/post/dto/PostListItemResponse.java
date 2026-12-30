package com.board.post.dto;

import java.time.LocalDateTime;

import com.board.post.domain.Post;

// commentCount(04. 댓글), recommendCount(추천)는 기능이 생기기 전까지 고정값
public record PostListItemResponse(
        Long id,
        String galleryCode,
        String title,
        String authorNickname,
        int commentCount,
        int viewCount,
        int recommendCount,
        boolean hasImage,
        LocalDateTime createdAt
) {

    public static PostListItemResponse from(Post post, String authorNickname, boolean hasImage) {
        return new PostListItemResponse(
                post.getId(),
                post.getGallery().getCode(),
                post.getTitle(),
                authorNickname,
                0,
                post.getViewCount(),
                0,
                hasImage,
                post.getCreatedAt());
    }
}
