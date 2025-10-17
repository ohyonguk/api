package com.vibepay.repository;

import com.vibepay.dto.response.MemberResponse;
import com.vibepay.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

/**
 * 회원 Mapper 인터페이스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Mapper
public interface MemberMapper {

    /**
     * 회원 ID로 조회
     *
     * @param id 회원 ID
     * @return 회원 정보
     */
    Optional<Member> selectById(@Param("id") Long id);

    /**
     * 로그인 ID로 조회
     *
     * @param loginId 로그인 ID
     * @return 회원 정보
     */
    Optional<Member> selectByLoginId(@Param("loginId") String loginId);

    /**
     * 이메일로 조회
     *
     * @param email 이메일
     * @return 회원 정보
     */
    Optional<Member> selectByEmail(@Param("email") String email);

    /**
     * 회원 ID로 조회 (응답 DTO)
     *
     * @param id 회원 ID
     * @return 회원 응답 정보
     */
    Optional<MemberResponse> selectResponseById(@Param("id") Long id);

    /**
     * 회원 등록
     *
     * @param member 회원 정보
     * @return 등록된 행 수
     */
    int insert(Member member);

    /**
     * 회원 정보 수정
     *
     * @param member 회원 정보
     * @return 수정된 행 수
     */
    int update(Member member);

    /**
     * 회원 삭제
     *
     * @param id 회원 ID
     * @return 삭제된 행 수
     */
    int deleteById(@Param("id") Long id);
}
