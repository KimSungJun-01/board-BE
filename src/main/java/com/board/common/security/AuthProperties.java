package com.board.common.security;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("auth")
public record AuthProperties(
        String jwtSecret,
        Duration accessTokenExpiration,
        Duration refreshTokenExpiration
) {
}
