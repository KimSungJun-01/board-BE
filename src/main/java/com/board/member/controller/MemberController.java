package com.board.member.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.board.member.dto.MemberResponse;
import com.board.member.dto.SignupRequest;
import com.board.member.dto.SignupResponse;
import com.board.member.service.MemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        Long id = memberService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new SignupResponse(id));
    }

    // 필터가 SecurityContext에 넣어 둔 principal(회원 id)을 받는다
    @GetMapping("/me")
    public ResponseEntity<MemberResponse> getMe(@AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(memberService.getMember(memberId));
    }
}
