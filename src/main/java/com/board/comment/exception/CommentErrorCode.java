package com.board.comment.exception;

import org.springframework.http.HttpStatus;

import com.board.common.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CommentErrorCode implements ErrorCode {

    // post 모듈의 PostErrorCode를 가져다 쓰지 않으려고 comment 모듈에도 둔다. 응답의 code는 같다
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "삭제되었거나 존재하지 않는 게시글입니다"),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "삭제되었거나 존재하지 않는 댓글입니다"),
    REPLY_DEPTH_EXCEEDED(HttpStatus.BAD_REQUEST, "대댓글에는 답글을 달 수 없습니다");

    private final HttpStatus status;
    private final String message;
}
