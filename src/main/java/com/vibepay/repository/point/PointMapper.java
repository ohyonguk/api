package com.vibepay.repository.point;

import com.vibepay.dto.response.point.PointTransactionResponse;
import com.vibepay.entity.Point;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 적립금 조회 Mapper (ReadOnly)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface PointMapper {

    /**
     * 현재 잔액 조회 (가장 최근 거래의 balance)
     * SELECT FOR UPDATE를 사용하여 동시성 제어
     *
     * @param memberId 회원 ID
     * @return 현재 잔액 (거래 내역이 없으면 null)
     */
    BigDecimal findCurrentBalanceForUpdate(@Param("memberId") Long memberId);

    /**
     * 현재 잔액 조회 (조회용)
     *
     * @param memberId 회원 ID
     * @return 현재 잔액 (거래 내역이 없으면 0)
     */
    BigDecimal findCurrentBalance(@Param("memberId") Long memberId);

    /**
     * 거래 내역 조회 (페이징)
     *
     * @param memberId 회원 ID
     * @param offset 시작 위치
     * @param limit 조회 건수
     * @return 거래 내역 목록
     */
    List<PointTransactionResponse> findTransactionsByMemberId(
            @Param("memberId") Long memberId,
            @Param("offset") int offset,
            @Param("limit") int limit);

    /**
     * 거래 내역 총 개수
     *
     * @param memberId 회원 ID
     * @return 총 거래 건수
     */
    int countTransactionsByMemberId(@Param("memberId") Long memberId);

    /**
     * 총 적립 금액 (CHARGE, REFUND 타입 합계)
     *
     * @param memberId 회원 ID
     * @return 총 적립 금액
     */
    BigDecimal getTotalEarned(@Param("memberId") Long memberId);

    /**
     * 총 사용 금액 (USE 타입 합계, 절댓값)
     *
     * @param memberId 회원 ID
     * @return 총 사용 금액
     */
    BigDecimal getTotalUsed(@Param("memberId") Long memberId);
}
