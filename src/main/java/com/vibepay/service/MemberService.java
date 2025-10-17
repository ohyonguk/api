package com.vibepay.service;

import com.vibepay.dto.request.MemberLoginRequest;
import com.vibepay.dto.request.MemberSignupRequest;
import com.vibepay.dto.request.MemberUpdateRequest;
import com.vibepay.dto.response.MemberLoginResponse;
import com.vibepay.dto.response.MemberResponse;

/**
 * 회원 서비스 인터페이스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
public interface MemberService {

    /**
     * 회원 가입
     *
     * @param request 회원가입 요청 정보
     * @return 회원 응답 정보
     */
    MemberResponse signup(MemberSignupRequest request);

    /**
     * 로그인
     *
     * @param request 로그인 요청 정보
     * @return 로그인 응답 정보 (JWT 토큰 포함)
     */
    MemberLoginResponse login(MemberLoginRequest request);

    /**
     * 내 정보 조회
     *
     * @param memberId 회원 ID
     * @return 회원 응답 정보
     */
    MemberResponse getMe(Long memberId);

    /**
     * 내 정보 수정
     *
     * @param memberId 회원 ID
     * @param request 회원 정보 수정 요청
     * @return 수정된 회원 정보
     */
    MemberResponse updateMe(Long memberId, MemberUpdateRequest request);

    /**
     * 회원 탈퇴
     *
     * @param memberId 회원 ID
     */
    void deleteMe(Long memberId);
}
