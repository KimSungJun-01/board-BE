package com.board.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

// API 명세의 공통 페이지 응답. page는 1부터 센다 (Spring Page는 0부터)
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
