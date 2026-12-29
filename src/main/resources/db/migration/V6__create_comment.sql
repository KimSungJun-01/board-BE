CREATE TABLE comment (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    post_id     BIGINT       NOT NULL,
    parent_id   BIGINT,
    member_id   BIGINT       NOT NULL,
    content     VARCHAR(400) NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    deleted_at  DATETIME(6),
    PRIMARY KEY (id),
    -- parent_id는 같은 comment 테이블이라 FK를 건다 (NULL이면 댓글, 값이 있으면 대댓글)
    -- post_id, member_id는 다른 모듈이라 FK를 걸지 않는다
    CONSTRAINT fk_comment_parent FOREIGN KEY (parent_id) REFERENCES comment (id)
);
