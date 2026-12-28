CREATE TABLE gallery (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    code         VARCHAR(30)  NOT NULL,
    name         VARCHAR(30)  NOT NULL,
    description  VARCHAR(200),
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_gallery_code UNIQUE (code)
);

-- 갤러리는 운영자가 정하는 고정 데이터라 생성 API 없이 여기서 넣는다
INSERT INTO gallery (code, name, description, created_at, updated_at) VALUES
    ('programming', '프로그래밍', '개발, 코딩, IT 이야기', NOW(6), NOW(6)),
    ('baseball', '야구', '프로야구, 메이저리그 이야기', NOW(6), NOW(6)),
    ('game', '게임', 'PC, 콘솔, 모바일 게임 이야기', NOW(6), NOW(6));
