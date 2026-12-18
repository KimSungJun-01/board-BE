package com.board.member.dto;

public record LoginResponse(String accessToken, MemberResponse member) {
}
