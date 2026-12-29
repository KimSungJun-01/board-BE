package com.board.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentCreateRequest(

        @NotBlank(message = "내용을 입력해 주세요")
        @Size(max = 400, message = "댓글은 400자 이하여야 합니다")
        String content,

        // null이면 댓글, 값이 있으면 그 댓글의 대댓글
        Long parentId
) {
}
