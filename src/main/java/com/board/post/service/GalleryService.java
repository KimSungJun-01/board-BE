package com.board.post.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.common.exception.BusinessException;
import com.board.post.domain.Gallery;
import com.board.post.dto.GalleryResponse;
import com.board.post.exception.PostErrorCode;
import com.board.post.repository.GalleryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GalleryService {

    private final GalleryRepository galleryRepository;

    public List<GalleryResponse> getGalleries() {
        return galleryRepository.findAll(Sort.by("id")).stream()
                .map(GalleryResponse::from)
                .toList();
    }

    public GalleryResponse getGallery(String code) {
        return GalleryResponse.from(findByCode(code));
    }

    // 게시글 작성·목록(#39, #40)에서 "이 갤러리가 있는지" 확인할 때도 쓴다
    public Gallery findByCode(String code) {
        return galleryRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException(PostErrorCode.GALLERY_NOT_FOUND));
    }
}
