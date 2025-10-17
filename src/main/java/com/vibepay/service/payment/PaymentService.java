package com.vibepay.service.payment;

import com.vibepay.dto.request.payment.PaymentApproveRequest;
import com.vibepay.dto.request.payment.PaymentCancelRequest;
import com.vibepay.dto.request.payment.PaymentPrepareRequest;
import com.vibepay.dto.response.payment.PaymentListResponse;
import com.vibepay.dto.response.payment.PaymentResponse;

/**
 * 결제 서비스 인터페이스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
public interface PaymentService {

    /**
     * 결제 준비
     * - 주문 정보 검증
     * - PG사 결제 요청 생성
     * - 결제 정보 DB 저장
     *
     * @param memberId 회원 ID
     * @param request 결제 준비 요청
     * @return 결제 정보
     */
    PaymentResponse preparePayment(Long memberId, PaymentPrepareRequest request);

    /**
     * 결제 승인
     * - PG사 승인 처리
     * - 주문 상태 업데이트
     * - 적립금 적립
     * - 결제 이력 기록
     *
     * @param memberId 회원 ID
     * @param request 결제 승인 요청
     * @return 결제 정보
     */
    PaymentResponse approvePayment(Long memberId, PaymentApproveRequest request);

    /**
     * 결제 취소
     * - PG사 취소 처리
     * - 주문 상태 업데이트
     * - 적립금 차감
     * - 결제 이력 기록
     *
     * @param memberId 회원 ID
     * @param paymentId 결제 ID
     * @param request 결제 취소 요청
     * @return 결제 정보
     */
    PaymentResponse cancelPayment(Long memberId, Long paymentId, PaymentCancelRequest request);

    /**
     * 결제 조회
     *
     * @param paymentId 결제 ID
     * @return 결제 정보
     */
    PaymentResponse getPayment(Long paymentId);

    /**
     * 내 결제 목록 조회 (페이징)
     *
     * @param memberId 회원 ID
     * @param page 페이지 번호
     * @param size 페이지 크기
     * @return 결제 목록
     */
    PaymentListResponse getMyPayments(Long memberId, int page, int size);
}
