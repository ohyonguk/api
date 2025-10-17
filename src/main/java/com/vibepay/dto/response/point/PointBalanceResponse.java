package com.vibepay.dto.response.point;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;

/**
 * 적립금 잔액 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PointBalanceResponse")
@Getter
@Setter
@ToString
public class PointBalanceResponse {

    @Schema(description = "현재 잔액", example = "50000")
    private BigDecimal balance;

    @Schema(description = "총 적립 금액", example = "100000")
    private BigDecimal totalEarned;

    @Schema(description = "총 사용 금액", example = "50000")
    private BigDecimal totalUsed;
}
