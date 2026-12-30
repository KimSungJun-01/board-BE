CREATE TABLE post_image (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    post_id        BIGINT       NOT NULL,
    image_key      VARCHAR(500) NOT NULL,
    original_name  VARCHAR(255) NOT NULL,
    sort_order     INT          NOT NULL,
    created_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    -- post는 같은 post 모듈이라 FK를 건다
    -- image_key는 S3 안의 위치(posts/uuid.png). 전체 주소는 응답할 때 만든다
    CONSTRAINT fk_post_image_post FOREIGN KEY (post_id) REFERENCES post (id)
);
