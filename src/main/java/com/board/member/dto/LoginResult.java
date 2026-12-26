package com.board.member.dto;

public record LoginResult(String accessToken, String refreshToken, MemberResponse member) {
}
