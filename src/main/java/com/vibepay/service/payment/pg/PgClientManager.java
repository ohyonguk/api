package com.vibepay.service.payment.pg;

import com.vibepay.constants.ResponseCode;
import com.vibepay.entity.Payment;
import com.vibepay.exception.PaymentException;
import com.vibepay.service.payment.pg.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * PG 클라이언트 매니저
 * - PG 타입에 따라 적절한 PG 클라이언트를 선택하여 호출
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PgClientManager {

    private final Map<String, PgClient> pgClients;

    /**
     * PG 타입에 해당하는 클라이언트 조회
     *
     * @param pgType PG 타입 (INICIS, NICEPAY)
     * @return PG 클라이언트
     */
    public PgClient getPgClient(String pgType) {
        PgClient pgClient = pgClients.values().stream()
                .filter(client -> client.getPgType().equalsIgnoreCase(pgType))
                .findFirst()
                .orElse(null);

        if (pgClient == null) {
            log.error("지원하지 않는 PG 타입: {}", pgType);
            throw new PaymentException(ResponseCode.INVALID_PARAMETER);
        }

        return pgClient;
    }

    /**
     * 결제 준비
     *
     * @param payment 결제 정보
     * @return PG 거래 ID
     */
    public String prepare(Payment payment) {
        PgClient pgClient = getPgClient(payment.getPgType());

        PgPrepareRequest request = PgPrepareRequest.builder()
                .orderId(String.valueOf(payment.getOrderId()))
                .orderName("주문번호: " + payment.getOrderId())
                .amount(payment.getPaymentAmount())
                .paymentMethod(payment.getPaymentMethod())
                .customerName("고객")  // TODO: 실제 고객 정보 연동
                .customerEmail("customer@example.com")
                .customerPhone("010-0000-0000")
                .returnUrl("http://localhost:3000/payment/callback")
                .merchantId(payment.getMemberId().toString())
                .build();

        PgPrepareResponse response = pgClient.prepare(request);

        if (!response.isSuccess()) {
            log.error("PG 준비 실패: pgType={}, errorCode={}, errorMessage={}",
                    payment.getPgType(), response.getErrorCode(), response.getErrorMessage());
            throw new PaymentException(ResponseCode.PG_PREPARE_FAILED);
        }

        return response.getTransactionId();
    }

    /**
     * 결제 승인
     *
     * @param payment 결제 정보
     * @return PG 승인 응답
     */
    public PgApproveResponse approve(Payment payment) {
        PgClient pgClient = getPgClient(payment.getPgType());

        PgApproveRequest request = PgApproveRequest.builder()
                .transactionId(payment.getPgTransactionId())
                .orderId(String.valueOf(payment.getOrderId()))
                .amount(payment.getPaymentAmount())
                .merchantId(payment.getMemberId().toString())
                .build();

        PgApproveResponse response = pgClient.approve(request);

        if (!response.isSuccess()) {
            log.error("PG 승인 실패: pgType={}, transactionId={}, errorCode={}, errorMessage={}",
                    payment.getPgType(), payment.getPgTransactionId(),
                    response.getErrorCode(), response.getErrorMessage());
        }

        return response;
    }

    /**
     * 결제 취소
     *
     * @param payment 결제 정보
     * @param cancelReason 취소 사유
     * @return PG 취소 응답
     */
    public PgCancelResponse cancel(Payment payment, String cancelReason) {
        PgClient pgClient = getPgClient(payment.getPgType());

        PgCancelRequest request = PgCancelRequest.builder()
                .transactionId(payment.getPgTransactionId())
                .orderId(String.valueOf(payment.getOrderId()))
                .cancelAmount(payment.getPaymentAmount())
                .cancelReason(cancelReason)
                .merchantId(payment.getMemberId().toString())
                .build();

        PgCancelResponse response = pgClient.cancel(request);

        if (!response.isSuccess()) {
            log.error("PG 취소 실패: pgType={}, transactionId={}, errorCode={}, errorMessage={}",
                    payment.getPgType(), payment.getPgTransactionId(),
                    response.getErrorCode(), response.getErrorMessage());
        }

        return response;
    }
}
