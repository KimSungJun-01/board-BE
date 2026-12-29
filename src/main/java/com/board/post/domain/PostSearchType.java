package com.board.post.domain;

import com.board.common.exception.BusinessException;
import com.board.common.exception.CommonErrorCode;

public enum PostSearchType {

    TITLE_CONTENT, TITLE, CONTENT, AUTHOR;

    // 주소에는 소문자(title_content)로 온다. 맞는 게 없으면 400
    public static PostSearchType from(String value) {
        for (PostSearchType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new BusinessException(CommonErrorCode.INVALID_INPUT);
    }
}
