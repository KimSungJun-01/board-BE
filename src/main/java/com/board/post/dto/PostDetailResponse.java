package com.board.post.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.board.post.domain.Post;

// commentCount(04. 댓글), recommendCount(추천)는 기능이 생기기 전까지 고정값
public record PostDetailResponse(
        Long id,
        String galleryCode,
        Long memberId,
        String title,
        String content,
        String authorNickname,
        int commentCount,
        int viewCount,
        int recommendCount,
        boolean hasImage,
        List<PostImageResponse> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PostDetailResponse from(Post post, String authorNickname, List<PostImageResponse> images) {
        return new PostDetailResponse(
                post.getId(),
                post.getGallery().getCode(),
                post.getMemberId(),
                post.getTitle(),
                post.getContent(),
                authorNickname,
                0,
                post.getViewCount(),
                0,
                !images.isEmpty(),
                images,
                post.getCreatedAt(),
                post.getUpdatedAt());
    }
}
