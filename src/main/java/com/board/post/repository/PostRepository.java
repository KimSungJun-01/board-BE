package com.board.post.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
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

    // 검색: 제목 또는 내용에 keyword가 들어 있는 글 (LIKE '%keyword%')
    Page<Post> findByGalleryAndDeletedAtIsNullAndTitleContainingOrderByIdDesc(
            Gallery gallery, String keyword, Pageable pageable);

    Page<Post> findByGalleryAndDeletedAtIsNullAndContentContainingOrderByIdDesc(
            Gallery gallery, String keyword, Pageable pageable);

    // 제목 "또는" 내용: 메서드 이름에 Or를 쓰면 조건을 양쪽에 반복해야 해서 JPQL로 직접 쓴다
    @Query("select p from Post p where p.gallery = :gallery and p.deletedAt is null "
            + "and (p.title like %:keyword% or p.content like %:keyword%) order by p.id desc")
    Page<Post> searchByTitleOrContent(
            @Param("gallery") Gallery gallery, @Param("keyword") String keyword, Pageable pageable);

    // 검색: 작성자
    Page<Post> findByGalleryAndMemberIdAndDeletedAtIsNullOrderByIdDesc(
            Gallery gallery, Long memberId, Pageable pageable);

    Optional<Post> findByIdAndDeletedAtIsNull(Long id);

    // 다른 모듈(comment)이 PostQueryApi로 글이 있는지 물을 때
    boolean existsByIdAndDeletedAtIsNull(Long id);

    // 인기글: 모든 갤러리에서 삭제되지 않은 글을 조회수순으로, 같으면 최신순으로 limit개
    List<Post> findByDeletedAtIsNullOrderByViewCountDescIdDesc(Limit limit);

    // 조회수만 DB에서 직접 올린다. Entity를 거치지 않아 @LastModifiedDate(updated_at)가 바뀌지 않는다
    @Modifying
    @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = :id and p.deletedAt is null")
    int increaseViewCount(@Param("id") Long id);
}
