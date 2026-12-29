package com.board.post.service;

import java.util.List;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.common.dto.PageResponse;
import com.board.common.exception.BusinessException;
import com.board.common.exception.CommonErrorCode;
import com.board.member.MemberQueryApi;
import com.board.post.domain.Gallery;
import com.board.post.domain.Post;
import com.board.post.domain.PostSearchType;
import com.board.post.dto.PostCreateRequest;
import com.board.post.dto.PostDetailResponse;
import com.board.post.dto.PostListItemResponse;
import com.board.post.dto.PostUpdateRequest;
import com.board.post.event.PostDeletedEvent;
import com.board.post.exception.PostErrorCode;
import com.board.post.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private static final Set<Integer> ALLOWED_PAGE_SIZES = Set.of(30, 50, 100);
    private static final int MAX_POPULAR_LIMIT = 10;

    private final PostRepository postRepository;
    private final GalleryService galleryService;
    private final MemberQueryApi memberQueryApi;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Long write(String galleryCode, Long memberId, PostCreateRequest request) {
        Gallery gallery = galleryService.findByCode(galleryCode);
        Post post = Post.create(gallery, memberId, request.title(), request.content());
        return postRepository.save(post).getId();
    }

    public PageResponse<PostListItemResponse> getPosts(
            String galleryCode, int page, int size, String searchType, String keyword) {
        if (page < 1 || !ALLOWED_PAGE_SIZES.contains(size)) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        PostSearchType type = PostSearchType.from(searchType);
        Gallery gallery = galleryService.findByCode(galleryCode);

        // API는 1페이지부터, Spring은 0페이지부터 센다
        Page<Post> posts = search(gallery, type, keyword, PageRequest.of(page - 1, size));

        return PageResponse.from(posts.map(post ->
                PostListItemResponse.from(post, memberQueryApi.getNickname(post.getMemberId()))));
    }

    private Page<Post> search(Gallery gallery, PostSearchType type, String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return postRepository.findByGalleryAndDeletedAtIsNullOrderByIdDesc(gallery, pageable);
        }
        String word = keyword.strip();
        return switch (type) {
            case TITLE -> postRepository.findByGalleryAndDeletedAtIsNullAndTitleContainingOrderByIdDesc(
                    gallery, word, pageable);
            case CONTENT -> postRepository.findByGalleryAndDeletedAtIsNullAndContentContainingOrderByIdDesc(
                    gallery, word, pageable);
            case TITLE_CONTENT -> postRepository.searchByTitleOrContent(gallery, word, pageable);
            // 닉네임 → 회원 번호를 member 모듈에 물어본 뒤, 그 회원의 글을 찾는다. 없는 닉네임이면 빈 목록
            case AUTHOR -> memberQueryApi.findIdByNickname(word)
                    .map(memberId -> postRepository.findByGalleryAndMemberIdAndDeletedAtIsNullOrderByIdDesc(
                            gallery, memberId, pageable))
                    .orElseGet(() -> Page.empty(pageable));
        };
    }

    public List<PostListItemResponse> getPopularPosts(int limit) {
        if (limit < 1 || limit > MAX_POPULAR_LIMIT) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT);
        }
        return postRepository.findByDeletedAtIsNullOrderByViewCountDescIdDesc(Limit.of(limit)).stream()
                .map(post -> PostListItemResponse.from(post, memberQueryApi.getNickname(post.getMemberId())))
                .toList();
    }

    // 조회수를 올리므로 쓰기 트랜잭션
    @Transactional
    public PostDetailResponse getPost(Long postId) {
        // 조회수를 먼저 올린 뒤 글을 읽는다. 순서를 바꾸면 읽어 둔 Post의 viewCount가 올리기 전 값이다
        postRepository.increaseViewCount(postId);
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new BusinessException(PostErrorCode.POST_NOT_FOUND));
        return PostDetailResponse.from(post, memberQueryApi.getNickname(post.getMemberId()));
    }

    @Transactional
    public void update(Long postId, Long memberId, PostUpdateRequest request) {
        Post post = findOwnPost(postId, memberId);
        post.update(request.title(), request.content());
    }

    @Transactional
    public void delete(Long postId, Long memberId) {
        Post post = findOwnPost(postId, memberId);
        post.delete();
        // 글이 삭제됐다고 알리기만 한다. 댓글 정리는 듣는 쪽(comment 모듈)이 한다
        eventPublisher.publishEvent(new PostDeletedEvent(postId));
    }

    // 글이 있는지(404) 먼저 보고, 그다음 내 글인지(403) 본다
    private Post findOwnPost(Long postId, Long memberId) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new BusinessException(PostErrorCode.POST_NOT_FOUND));
        if (!post.getMemberId().equals(memberId)) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
        return post;
    }
}
