package com.vibepay.service;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.MemberLoginRequest;
import com.vibepay.dto.request.MemberSignupRequest;
import com.vibepay.dto.request.MemberUpdateRequest;
import com.vibepay.dto.response.MemberLoginResponse;
import com.vibepay.dto.response.MemberResponse;
import com.vibepay.entity.Member;
import com.vibepay.exception.BusinessException;
import com.vibepay.exception.UnauthorizedException;
import com.vibepay.repository.MemberMapper;
import com.vibepay.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 서비스 구현 클래스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 회원 가입
     * - 중복 ID/이메일 검증
     * - 비밀번호 암호화
     * - 회원 정보 저장
     */
    @Override
    @Transactional
    public MemberResponse signup(MemberSignupRequest request) {
        log.info("회원가입 시작: loginId={}", request.getLoginId());

        // 중복 로그인 ID 검증
        memberMapper.selectByLoginId(request.getLoginId()).ifPresent(member -> {
            throw new BusinessException(ResponseCode.DUPLICATE_DATA);
        });

        // 중복 이메일 검증
        memberMapper.selectByEmail(request.getEmail()).ifPresent(member -> {
            throw new BusinessException(ResponseCode.DUPLICATE_DATA);
        });

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 회원 Entity 생성
        Member member = new Member();
        member.setLoginId(request.getLoginId());
        member.setPassword(encodedPassword);
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setPhone(request.getPhone());
        member.setAddress(request.getAddress());

        // 회원 저장
        int insertedRows = memberMapper.insert(member);
        if (insertedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("회원가입 완료: memberId={}, loginId={}", member.getId(), member.getLoginId());

        // 회원 정보 조회 및 반환
        return memberMapper.selectResponseById(member.getId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    /**
     * 로그인
     * - 사용자 인증
     * - 비밀번호 검증
     * - JWT 토큰 발급
     */
    @Override
    @Transactional(readOnly = true)
    public MemberLoginResponse login(MemberLoginRequest request) {
        log.info("로그인 시도: loginId={}", request.getLoginId());

        // 사용자 조회
        Member member = memberMapper.selectByLoginId(request.getLoginId())
                .orElseThrow(() -> new UnauthorizedException(ResponseCode.INVALID_CREDENTIALS));

        // 비밀번호 검증
        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            log.warn("비밀번호 불일치: loginId={}", request.getLoginId());
            throw new UnauthorizedException(ResponseCode.INVALID_CREDENTIALS);
        }

        // JWT 토큰 생성
        String accessToken = jwtTokenProvider.generateToken(
                member.getId(),
                member.getLoginId(),
                member.getEmail()
        );

        // 회원 정보 조회
        MemberResponse memberResponse = memberMapper.selectResponseById(member.getId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        log.info("로그인 성공: memberId={}, loginId={}", member.getId(), member.getLoginId());

        return MemberLoginResponse.of(accessToken, memberResponse);
    }

    /**
     * 내 정보 조회
     */
    @Override
    @Transactional(readOnly = true)
    public MemberResponse getMe(Long memberId) {
        log.debug("회원 정보 조회: memberId={}", memberId);

        return memberMapper.selectResponseById(memberId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    /**
     * 내 정보 수정
     */
    @Override
    @Transactional
    public MemberResponse updateMe(Long memberId, MemberUpdateRequest request) {
        log.info("회원 정보 수정 시작: memberId={}", memberId);

        // 회원 존재 확인
        Member member = memberMapper.selectById(memberId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 이메일 변경 시 중복 검증
        if (request.getEmail() != null && !request.getEmail().equals(member.getEmail())) {
            memberMapper.selectByEmail(request.getEmail()).ifPresent(existingMember -> {
                throw new BusinessException(ResponseCode.DUPLICATE_DATA);
            });
        }

        // 수정할 정보 설정
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setPhone(request.getPhone());
        member.setAddress(request.getAddress());

        // 회원 정보 수정
        int updatedRows = memberMapper.update(member);
        if (updatedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("회원 정보 수정 완료: memberId={}", memberId);

        // 수정된 회원 정보 조회 및 반환
        return memberMapper.selectResponseById(memberId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    /**
     * 회원 탈퇴
     */
    @Override
    @Transactional
    public void deleteMe(Long memberId) {
        log.info("회원 탈퇴 시작: memberId={}", memberId);

        // 회원 존재 확인
        memberMapper.selectById(memberId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 회원 삭제
        int deletedRows = memberMapper.deleteById(memberId);
        if (deletedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("회원 탈퇴 완료: memberId={}", memberId);
    }
}
