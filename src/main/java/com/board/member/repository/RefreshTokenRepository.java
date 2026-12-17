package com.board.member.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.board.member.domain.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
}
