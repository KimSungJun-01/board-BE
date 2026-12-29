package com.board.member.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.board.member.domain.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByLoginId(String loginId);

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    Optional<Member> findByLoginId(String loginId);

    Optional<Member> findByNickname(String nickname);
}
