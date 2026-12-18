package com.board.member.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.common.exception.BusinessException;
import com.board.common.security.AuthProperties;
import com.board.common.security.JwtProvider;
import com.board.member.domain.Member;
import com.board.member.domain.RefreshToken;
import com.board.member.dto.LoginRequest;
import com.board.member.dto.LoginResult;
import com.board.member.dto.MemberResponse;
import com.board.member.exception.MemberErrorCode;
import com.board.member.repository.MemberRepository;
import com.board.member.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthProperties authProperties;

    @Transactional
    public LoginResult login(LoginRequest request) {
        Member member = memberRepository.findByLoginId(request.loginId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new BusinessException(MemberErrorCode.INVALID_CREDENTIALS);
        }

        String accessToken = jwtProvider.createAccessToken(member.getId());

        String refreshToken = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plus(authProperties.refreshTokenExpiration());
        refreshTokenRepository.save(RefreshToken.create(member.getId(), refreshToken, expiresAt));

        return new LoginResult(accessToken, refreshToken, MemberResponse.from(member));
    }
}
