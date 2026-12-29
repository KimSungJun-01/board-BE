package com.board.comment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.board.comment.dto.CommentCreateRequest;
import com.board.comment.dto.CommentCreateResponse;
import com.board.comment.dto.CommentResponse;
import com.board.comment.service.CommentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 작성자는 요청 본문이 아니라 토큰(필터가 넣어 둔 principal)에서 꺼낸다
    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommentCreateResponse> write(
            @PathVariable Long postId,
            @AuthenticationPrincipal Long memberId,
            @Valid @RequestBody CommentCreateRequest request) {
        Long id = commentService.write(postId, memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new CommentCreateResponse(id));
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getComments(postId));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable Long commentId, @AuthenticationPrincipal Long memberId) {
        commentService.delete(commentId, memberId);
        return ResponseEntity.noContent().build();
    }
}
