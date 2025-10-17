package com.vibepay.service.point;

import com.vibepay.dto.request.point.PointChargeRequest;
import com.vibepay.dto.request.point.PointRefundRequest;
import com.vibepay.dto.response.point.PointBalanceResponse;
import com.vibepay.dto.response.point.PointTransactionListResponse;

import java.math.BigDecimal;

/**
 * 적립금 서비스 인터페이스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
public interface PointService {

    /**
     * 잔액 조회
     *
     * @param memberId 회원 ID
     * @return 적립금 잔액 정보
     */
    PointBalanceResponse getBalance(Long memberId);

    /**
     * 적립금 충전
     *
     * @param memberId 회원 ID
     * @param request 충전 요청 정보
     */
    void charge(Long memberId, PointChargeRequest request);

    /**
     * 거래 내역 조회
     *
     * @param memberId 회원 ID
     * @param page 페이지 번호 (0부터 시작)
     * @param size 페이지 크기
     * @return 거래 내역 목록
     */
    PointTransactionListResponse getTransactions(Long memberId, int page, int size);

    /**
     * 적립금 환불
     *
     * @param memberId 회원 ID
     * @param request 환불 요청 정보
     */
    void refund(Long memberId, PointRefundRequest request);

    /**
     * 적립금 사용 (내부 메서드, 결제 시 호출)
     *
     * @param memberId 회원 ID
     * @param paymentId 결제 ID
     * @param amount 사용 금액
     * @param description 사용 설명
     */
    void use(Long memberId, Long paymentId, BigDecimal amount, String description);
}
