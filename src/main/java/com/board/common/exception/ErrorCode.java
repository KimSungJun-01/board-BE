package com.board.common.exception;

import org.springframework.http.HttpStatus;

public interface ErrorCode {

    HttpStatus getStatus();

    String getMessage();

    // enum이 기본으로 가진 메서드라 enum에서는 따로 구현하지 않아도 된다
    String name();
}
