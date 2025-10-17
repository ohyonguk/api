package com.vibepay.service.payment.pg.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * PG 결제 준비 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Getter
@Builder
@ToString
public class PgPrepareResponse {

    private boolean success;         // 성공 여부
    private String transactionId;    // PG 거래 ID
    private String errorCode;        // 에러 코드
    private String errorMessage;     // 에러 메시지
}
