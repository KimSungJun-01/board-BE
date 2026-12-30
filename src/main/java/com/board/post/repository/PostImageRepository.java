package com.board.post.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.board.post.domain.Post;
import com.board.post.domain.PostImage;

public interface PostImageRepository extends JpaRepository<PostImage, Long> {

    // 상세: 글의 이미지를 순서대로
    List<PostImage> findByPostOrderBySortOrder(Post post);

    // 목록: 이미지가 하나라도 있는지
    boolean existsByPost(Post post);
}
