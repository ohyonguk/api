package com.vibepay.dto.request.point;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;

/**
 * 적립금 충전 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PointChargeRequest")
@Getter
@Setter
@ToString
public class PointChargeRequest {

    @Schema(description = "충전 금액", example = "10000")
    @NotNull(message = "충전 금액은 필수입니다")
    @Positive(message = "충전 금액은 0보다 커야 합니다")
    private BigDecimal amount;

    @Schema(description = "충전 사유", example = "프로모션 적립금")
    private String description;
}
