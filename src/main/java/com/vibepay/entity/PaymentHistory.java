package com.vibepay.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 결제 이력 Entity
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PaymentHistory")
@Getter
@Setter
@ToString
public class PaymentHistory {

    private Long id;
    private Long paymentId;
    private String action;  // PREPARE, APPROVE, CANCEL
    private String status;
    private BigDecimal amount;
    private String pgResponse;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime createdAt;
}
