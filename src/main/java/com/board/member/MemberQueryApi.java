package com.board.member;

import java.util.Optional;

// member 모듈이 다른 모듈에 여는 조회 창구.
// 다른 모듈은 Member Entity, MemberRepository 대신 이 인터페이스만 쓴다
public interface MemberQueryApi {

    String getNickname(Long memberId);

    // 닉네임이 정확히 같은 회원의 번호. 없으면 비어 있다
    Optional<Long> findIdByNickname(String nickname);
}
