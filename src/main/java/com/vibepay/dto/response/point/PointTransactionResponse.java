package com.vibepay.dto.response.point;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 적립금 거래 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PointTransactionResponse")
@Getter
@Setter
@ToString
public class PointTransactionResponse {

    @Schema(description = "거래 ID", example = "1")
    private Long id;

    @Schema(description = "거래 유형", example = "CHARGE", allowableValues = {"CHARGE", "USE", "REFUND"})
    private String type;

    @Schema(description = "거래 금액", example = "10000")
    private BigDecimal amount;

    @Schema(description = "거래 후 잔액", example = "50000")
    private BigDecimal balance;

    @Schema(description = "거래 설명", example = "프로모션 적립금")
    private String description;

    @Schema(description = "거래 일시", example = "2025-10-16T10:30:00")
    private LocalDateTime createdAt;
}
