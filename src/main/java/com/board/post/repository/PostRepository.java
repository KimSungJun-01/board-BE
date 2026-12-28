package com.board.post.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.board.post.domain.Gallery;
import com.board.post.domain.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

    // 이 갤러리의 글 중 삭제되지 않은 글을 최신순으로, 한 페이지만큼
    Page<Post> findByGalleryAndDeletedAtIsNullOrderByIdDesc(Gallery gallery, Pageable pageable);

    Optional<Post> findByIdAndDeletedAtIsNull(Long id);

    // 조회수만 DB에서 직접 올린다. Entity를 거치지 않아 @LastModifiedDate(updated_at)가 바뀌지 않는다
    @Modifying
    @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = :id and p.deletedAt is null")
    int increaseViewCount(@Param("id") Long id);
}
