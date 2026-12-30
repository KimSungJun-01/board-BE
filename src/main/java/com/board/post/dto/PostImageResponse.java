package com.board.post.dto;

public record PostImageResponse(
        Long id,
        String imageUrl,
        String originalName
) {
}
