package com.board.common.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("storage.s3")
public record S3Properties(
        String bucket,
        String region
) {
}
