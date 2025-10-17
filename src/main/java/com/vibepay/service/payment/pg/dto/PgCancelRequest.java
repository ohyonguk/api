package com.vibepay.service.payment.pg.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * PG 결제 취소 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Getter
@Builder
@ToString
public class PgCancelRequest {

    private String transactionId;    // PG 거래 ID
    private String orderId;          // 주문 ID
    private BigDecimal cancelAmount; // 취소 금액
    private String cancelReason;     // 취소 사유
    private String merchantId;       // 가맹점 ID
}
