package com.vibepay.service.payment.pg.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * PG 결제 준비 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Getter
@Builder
@ToString
public class PgPrepareRequest {

    private String orderId;          // 주문 ID
    private String orderName;        // 주문명
    private BigDecimal amount;       // 결제 금액
    private String paymentMethod;    // 결제 수단 (CARD, BANK)
    private String customerName;     // 고객명
    private String customerEmail;    // 고객 이메일
    private String customerPhone;    // 고객 전화번호
    private String returnUrl;        // 결과 전송 URL
    private String merchantId;       // 가맹점 ID
}
