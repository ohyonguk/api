package com.vibepay.service.payment.pg.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PG 결제 승인 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Getter
@Builder
@ToString
public class PgApproveResponse {

    private boolean success;         // 성공 여부
    private String transactionId;    // PG 거래 ID
    private String approvalNumber;   // 승인 번호
    private BigDecimal approvedAmount; // 승인 금액
    private LocalDateTime approvedAt; // 승인 시간
    private String errorCode;        // 에러 코드
    private String errorMessage;     // 에러 메시지
}
