package com.board.common.storage;

import org.springframework.web.multipart.MultipartFile;

// 이미지 저장소 창구. 서비스는 S3를 직접 모르고 이 인터페이스만 쓴다
public interface ImageStorage {

    // 파일을 올리고 저장 위치(키)를 돌려준다. 예: upload("posts", file) → "posts/uuid.png"
    String upload(String directory, MultipartFile file);

    // #61에서 사용
    void delete(String key);

    // 키로 브라우저에서 열 수 있는 주소를 만든다
    String getUrl(String key);
}
