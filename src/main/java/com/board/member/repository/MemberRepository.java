package com.board.member.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.board.member.domain.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);
}
