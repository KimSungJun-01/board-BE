package com.board.post.event;

// 게시글이 삭제됐다는 알림. post 모듈은 누가 듣는지 모른다
// 다른 모듈이 봐도 되는 post 모듈의 바깥 부분이다 (PostQueryApi처럼)
public record PostDeletedEvent(Long postId) {
}
