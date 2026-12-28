package com.board.post.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.post.domain.Gallery;
import com.board.post.domain.Post;
import com.board.post.dto.PostCreateRequest;
import com.board.post.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final GalleryService galleryService;

    @Transactional
    public Long write(String galleryCode, Long memberId, PostCreateRequest request) {
        Gallery gallery = galleryService.findByCode(galleryCode);
        Post post = Post.create(gallery, memberId, request.title(), request.content());
        return postRepository.save(post).getId();
    }
}
