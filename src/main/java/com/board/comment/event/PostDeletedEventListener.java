package com.board.comment.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.board.comment.service.CommentService;
import com.board.post.event.PostDeletedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PostDeletedEventListener {

    private final CommentService commentService;

    // 글 삭제가 커밋된 뒤에 받는다. 글 삭제가 롤백되면 이 메서드는 불리지 않는다
    // 커밋이 끝나 원래 트랜잭션은 닫혔으므로, 새 트랜잭션(REQUIRES_NEW)을 열어야 댓글 변경이 DB에 반영된다
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handle(PostDeletedEvent event) {
        commentService.deleteAllByPostId(event.postId());
    }
}
