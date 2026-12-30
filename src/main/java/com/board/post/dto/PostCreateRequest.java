package com.board.post.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// multipart/form-data의 칸(title, content, images)이 같은 이름의 필드에 채워진다 (@ModelAttribute)
public record PostCreateRequest(

        @NotBlank(message = "제목을 입력해 주세요")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다")
        String title,

        @NotBlank(message = "내용을 입력해 주세요")
        String content,

        // 없어도 된다. 장당 크기(10MB)는 Spring 설정이 먼저 막는다
        @Size(max = 10, message = "이미지는 10장까지 올릴 수 있습니다")
        List<MultipartFile> images
) {
}
