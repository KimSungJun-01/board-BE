package com.board.member.domain;

import com.board.common.entity.BaseTimeEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String loginId;

    private String email;

    private String password;

    private String nickname;

    public static Member create(String loginId, String email, String encodedPassword, String nickname) {
        Member member = new Member();
        member.loginId = loginId;
        member.email = email;
        member.password = encodedPassword;
        member.nickname = nickname;
        return member;
    }
}
