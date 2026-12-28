package com.board.post.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.board.post.domain.Gallery;
import com.board.post.domain.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

    // 이 갤러리의 글 중 삭제되지 않은 글을 최신순으로, 한 페이지만큼
    Page<Post> findByGalleryAndDeletedAtIsNullOrderByIdDesc(Gallery gallery, Pageable pageable);

    Optional<Post> findByIdAndDeletedAtIsNull(Long id);
}
