package com.board.post;

// post 모듈이 다른 모듈에 여는 조회 창구.
// 다른 모듈은 Post Entity, PostRepository 대신 이 인터페이스만 쓴다
public interface PostQueryApi {

    // 삭제되지 않은 글이 있으면 true
    boolean exists(Long postId);
}
