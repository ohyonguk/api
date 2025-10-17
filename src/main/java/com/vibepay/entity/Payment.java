package com.vibepay.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 결제 Entity
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("Payment")
@Getter
@Setter
@ToString
public class Payment {

    private Long id;
    private Long orderId;
    private Long memberId;
    private String pgType;  // INICIS, NICEPAY
    private String paymentMethod;  // CARD, BANK, POINT
    private BigDecimal paymentAmount;
    private BigDecimal pointAmount;
    private BigDecimal totalAmount;
    private String status;  // PREPARED, APPROVED, CANCELLED, FAILED
    private String pgTransactionId;
    private String pgApprovalNumber;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime preparedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
