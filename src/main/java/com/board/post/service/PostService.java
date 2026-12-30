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
import org.springframework.web.multipart.MultipartFile;

import com.board.common.dto.PageResponse;
import com.board.common.exception.BusinessException;
import com.board.common.exception.CommonErrorCode;
import com.board.common.storage.ImageStorage;
import com.board.member.MemberQueryApi;
import com.board.post.domain.Gallery;
import com.board.post.domain.Post;
import com.board.post.domain.PostImage;
import com.board.post.domain.PostSearchType;
import com.board.post.dto.PostCreateRequest;
import com.board.post.dto.PostDetailResponse;
import com.board.post.dto.PostImageResponse;
import com.board.post.dto.PostListItemResponse;
import com.board.post.dto.PostUpdateRequest;
import com.board.post.event.PostDeletedEvent;
import com.board.post.exception.PostErrorCode;
import com.board.post.repository.PostImageRepository;
import com.board.post.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private static final Set<Integer> ALLOWED_PAGE_SIZES = Set.of(30, 50, 100);
    private static final int MAX_POPULAR_LIMIT = 10;
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final String IMAGE_DIRECTORY = "posts";

    private final PostRepository postRepository;
    private final PostImageRepository postImageRepository;
    private final ImageStorage imageStorage;
    private final GalleryService galleryService;
    private final MemberQueryApi memberQueryApi;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Long write(String galleryCode, Long memberId, PostCreateRequest request) {
        Gallery gallery = galleryService.findByCode(galleryCode);
        List<MultipartFile> images = validImages(request.images());
        Post post = postRepository.save(Post.create(gallery, memberId, request.title(), request.content()));

        // 트랜잭션 안에서 S3에 올린다. 중간에 실패하면 DB는 롤백되지만 이미 올린 파일은 S3에 남는다 (#60에서 알고 넘어감)
        for (int i = 0; i < images.size(); i++) {
            MultipartFile image = images.get(i);
            String key = imageStorage.upload(IMAGE_DIRECTORY, image);
            postImageRepository.save(PostImage.create(post, key, image.getOriginalFilename(), i));
        }
        return post.getId();
    }

    // 파일을 고르지 않으면 빈 칸이 넘어올 수 있어서 빼고, 남은 파일이 이미지인지 확인한다
    // Content-Type은 보내는 쪽이 바꿀 수 있어서 완벽한 검사는 아니다
    private List<MultipartFile> validImages(List<MultipartFile> images) {
        if (images == null) {
            return List.of();
        }
        List<MultipartFile> files = images.stream().filter(file -> !file.isEmpty()).toList();
        for (MultipartFile file : files) {
            // 종류 표시가 없는 칸도 있다. Set.of()의 contains(null)은 예외를 던지므로 null을 먼저 본다
            String type = file.getContentType();
            if (type == null || !ALLOWED_IMAGE_TYPES.contains(type)) {
                throw new BusinessException(PostErrorCode.INVALID_IMAGE_TYPE);
            }
        }
        return files;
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

        return PageResponse.from(posts.map(this::toListItem));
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
                .map(this::toListItem)
                .toList();
    }

    // 목록·인기글 항목: 글마다 작성자 닉네임과 이미지가 있는지 물어본다
    private PostListItemResponse toListItem(Post post) {
        return PostListItemResponse.from(
                post, memberQueryApi.getNickname(post.getMemberId()), postImageRepository.existsByPost(post));
    }

    // 조회수를 올리므로 쓰기 트랜잭션
    @Transactional
    public PostDetailResponse getPost(Long postId) {
        // 조회수를 먼저 올린 뒤 글을 읽는다. 순서를 바꾸면 읽어 둔 Post의 viewCount가 올리기 전 값이다
        postRepository.increaseViewCount(postId);
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new BusinessException(PostErrorCode.POST_NOT_FOUND));
        // DB에는 키만 있으므로, 응답할 때 브라우저에서 열 수 있는 주소로 바꾼다
        List<PostImageResponse> images = postImageRepository.findByPostOrderBySortOrder(post).stream()
                .map(image -> new PostImageResponse(
                        image.getId(), imageStorage.getUrl(image.getImageKey()), image.getOriginalName()))
                .toList();
        return PostDetailResponse.from(post, memberQueryApi.getNickname(post.getMemberId()), images);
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
