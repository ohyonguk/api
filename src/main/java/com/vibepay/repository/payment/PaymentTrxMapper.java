package com.vibepay.repository.payment;

import com.vibepay.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 결제 등록/수정/삭제 Mapper (Read/Write)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface PaymentTrxMapper {

    /**
     * 결제 등록
     *
     * @param payment 결제 정보
     * @return 등록된 행 수
     */
    int insertPayment(Payment payment);

    /**
     * 결제 정보 수정
     *
     * @param payment 결제 정보
     * @return 수정된 행 수
     */
    int updatePayment(Payment payment);

    /**
     * 결제 상태 수정
     *
     * @param paymentId 결제 ID
     * @param status 변경할 상태
     * @return 수정된 행 수
     */
    int updatePaymentStatus(
            @Param("paymentId") Long paymentId,
            @Param("status") String status);

    /**
     * 결제 승인 정보 수정
     *
     * @param paymentId 결제 ID
     * @param pgTransactionId PG 거래 ID
     * @param pgApprovalNumber PG 승인 번호
     * @param status 결제 상태
     * @return 수정된 행 수
     */
    int updatePaymentApproval(
            @Param("paymentId") Long paymentId,
            @Param("pgTransactionId") String pgTransactionId,
            @Param("pgApprovalNumber") String pgApprovalNumber,
            @Param("status") String status);

    /**
     * 결제 취소 정보 수정
     *
     * @param paymentId 결제 ID
     * @param status 결제 상태
     * @return 수정된 행 수
     */
    int updatePaymentCancel(
            @Param("paymentId") Long paymentId,
            @Param("status") String status);

    /**
     * 결제 오류 정보 수정
     *
     * @param paymentId 결제 ID
     * @param errorCode 오류 코드
     * @param errorMessage 오류 메시지
     * @param status 결제 상태
     * @return 수정된 행 수
     */
    int updatePaymentError(
            @Param("paymentId") Long paymentId,
            @Param("errorCode") String errorCode,
            @Param("errorMessage") String errorMessage,
            @Param("status") String status);
}
