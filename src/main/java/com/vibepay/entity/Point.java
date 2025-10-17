package com.vibepay.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 적립금 Entity
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("Point")
@Getter
@Setter
@ToString
public class Point {

    private Long id;
    private Long memberId;
    private String type;  // CHARGE, USE, REFUND
    private BigDecimal amount;
    private BigDecimal balance;
    private String description;
    private Long orderId;
    private Long paymentId;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
