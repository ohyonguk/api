package com.vibepay.repository.payment;

import com.vibepay.dto.response.payment.PaymentResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 결제 조회 Mapper (ReadOnly)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface PaymentMapper {

    /**
     * 결제 ID로 결제 조회
     *
     * @param paymentId 결제 ID
     * @return 결제 정보
     */
    Optional<PaymentResponse> selectPaymentById(@Param("paymentId") Long paymentId);

    /**
     * 회원 ID로 결제 목록 조회 (페이징)
     *
     * @param memberId 회원 ID
     * @param offset 시작 위치
     * @param limit 조회 개수
     * @return 결제 목록
     */
    List<PaymentResponse> selectPaymentsByMemberId(
            @Param("memberId") Long memberId,
            @Param("offset") int offset,
            @Param("limit") int limit);

    /**
     * 회원 ID로 결제 총 개수 조회
     *
     * @param memberId 회원 ID
     * @return 결제 총 개수
     */
    long countPaymentsByMemberId(@Param("memberId") Long memberId);

    /**
     * 주문 ID로 결제 조회
     *
     * @param orderId 주문 ID
     * @return 결제 정보
     */
    Optional<PaymentResponse> selectPaymentByOrderId(@Param("orderId") Long orderId);

    /**
     * PG 거래 ID로 결제 조회
     *
     * @param pgTransactionId PG 거래 ID
     * @return 결제 정보
     */
    Optional<PaymentResponse> selectPaymentByPgTransactionId(@Param("pgTransactionId") String pgTransactionId);
}
