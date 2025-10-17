package com.vibepay.service.payment.pg.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PG 결제 취소 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Getter
@Builder
@ToString
public class PgCancelResponse {

    private boolean success;         // 성공 여부
    private String transactionId;    // PG 거래 ID
    private String cancelNumber;     // 취소 번호
    private BigDecimal canceledAmount; // 취소 금액
    private LocalDateTime canceledAt; // 취소 시간
    private String errorCode;        // 에러 코드
    private String errorMessage;     // 에러 메시지
}
