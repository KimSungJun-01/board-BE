package com.board.post.exception;

import org.springframework.http.HttpStatus;

import com.board.common.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PostErrorCode implements ErrorCode {

    GALLERY_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 갤러리입니다"),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "삭제되었거나 존재하지 않는 게시글입니다");

    private final HttpStatus status;
    private final String message;
}
