package com.board.common.storage;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class S3Config {

    // 자격 증명은 지정하지 않는다. SDK가 정해진 순서로 찾는다 (로컬: ~/.aws, EC2: IAM 역할)
    // 만들 때는 AWS에 접속하지 않으므로, 키가 없는 CI에서도 앱이 뜬다
    @Bean
    public S3Client s3Client(S3Properties properties) {
        return S3Client.builder()
                .region(Region.of(properties.region()))
                .build();
    }
}
