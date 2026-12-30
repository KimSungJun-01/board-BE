package com.board.post.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.board.common.dto.PageResponse;
import com.board.post.dto.PostCreateRequest;
import com.board.post.dto.PostCreateResponse;
import com.board.post.dto.PostDetailResponse;
import com.board.post.dto.PostListItemResponse;
import com.board.post.dto.PostUpdateRequest;
import com.board.post.service.PostService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 작성자는 요청 본문이 아니라 토큰(필터가 넣어 둔 principal)에서 꺼낸다
    // 글자와 파일을 함께 받으려고 JSON(@RequestBody) 대신 multipart/form-data(@ModelAttribute)로 받는다
    @PostMapping(value = "/galleries/{code}/posts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostCreateResponse> write(
            @PathVariable String code,
            @AuthenticationPrincipal Long memberId,
            @Valid @ModelAttribute PostCreateRequest request) {
        Long id = postService.write(code, memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PostCreateResponse(id));
    }

    @GetMapping("/galleries/{code}/posts")
    public ResponseEntity<PageResponse<PostListItemResponse>> getPosts(
            @PathVariable String code,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "title_content") String searchType,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(postService.getPosts(code, page, size, searchType, keyword));
    }

    @GetMapping("/posts/popular")
    public ResponseEntity<List<PostListItemResponse>> getPopularPosts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(postService.getPopularPosts(limit));
    }

    @GetMapping("/posts/{postId}")
    public ResponseEntity<PostDetailResponse> getPost(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.getPost(postId));
    }

    @PutMapping("/posts/{postId}")
    public ResponseEntity<Void> update(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long memberId,
            @Valid @RequestBody PostUpdateRequest request) {
        postService.update(postId, memberId, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Void> delete(@PathVariable Long postId, @AuthenticationPrincipal Long memberId) {
        postService.delete(postId, memberId);
        return ResponseEntity.noContent().build();
    }
}
