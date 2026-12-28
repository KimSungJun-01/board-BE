package com.board.member.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.board.common.exception.BusinessException;
import com.board.member.MemberQueryApi;
import com.board.member.exception.MemberErrorCode;
import com.board.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberQueryService implements MemberQueryApi {

    private final MemberRepository memberRepository;

    @Override
    public String getNickname(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND))
                .getNickname();
    }
}
