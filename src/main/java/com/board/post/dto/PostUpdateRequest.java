package com.board.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 지금은 작성 요청과 같지만, 05. 이미지에서 수정에만 keepImageIds가 추가된다
public record PostUpdateRequest(

        @NotBlank(message = "제목을 입력해 주세요")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다")
        String title,

        @NotBlank(message = "내용을 입력해 주세요")
        String content
) {
}
