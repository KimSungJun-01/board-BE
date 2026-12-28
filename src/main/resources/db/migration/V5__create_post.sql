CREATE TABLE post (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    gallery_id  BIGINT       NOT NULL,
    member_id   BIGINT       NOT NULL,
    title       VARCHAR(100) NOT NULL,
    content     TEXT         NOT NULL,
    view_count  INT          NOT NULL DEFAULT 0,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    deleted_at  DATETIME(6),
    PRIMARY KEY (id),
    -- gallery는 같은 post 모듈이라 FK를 건다. member_id는 다른 모듈이라 FK를 걸지 않는다
    CONSTRAINT fk_post_gallery FOREIGN KEY (gallery_id) REFERENCES gallery (id)
);
