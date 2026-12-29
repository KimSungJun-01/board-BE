package com.board.post.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.post.PostQueryApi;
import com.board.post.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostQueryService implements PostQueryApi {

    private final PostRepository postRepository;

    @Override
    public boolean exists(Long postId) {
        return postRepository.existsByIdAndDeletedAtIsNull(postId);
    }
}
