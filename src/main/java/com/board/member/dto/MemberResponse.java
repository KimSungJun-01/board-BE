package com.board.member.dto;

import com.board.member.domain.Member;

public record MemberResponse(Long id, String loginId, String email, String nickname) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getLoginId(), member.getEmail(), member.getNickname());
    }
}
