package com.vibepay.dto.request.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 결제 준비 Request DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PaymentPrepareRequest")
@Getter
@Setter
@ToString
public class PaymentPrepareRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "주문 ID", example = "1", required = true)
    @NotNull(message = "주문 ID는 필수입니다")
    @Positive(message = "주문 ID는 양수여야 합니다")
    private Long orderId;

    @Schema(description = "PG사 유형", example = "INICIS", allowableValues = {"INICIS", "NICEPAY"}, required = true)
    @NotBlank(message = "PG사 유형은 필수입니다")
    @Pattern(regexp = "^(INICIS|NICEPAY)$", message = "PG사 유형은 INICIS 또는 NICEPAY만 가능합니다")
    private String pgType;

    @Schema(description = "결제 수단", example = "CARD", allowableValues = {"CARD", "BANK", "POINT"}, required = true)
    @NotBlank(message = "결제 수단은 필수입니다")
    @Pattern(regexp = "^(CARD|BANK|POINT)$", message = "결제 수단은 CARD, BANK, POINT만 가능합니다")
    private String paymentMethod;

    @Schema(description = "결제 금액", example = "10000", required = true)
    @NotNull(message = "결제 금액은 필수입니다")
    @DecimalMin(value = "0", inclusive = false, message = "결제 금액은 0보다 커야 합니다")
    private BigDecimal paymentAmount;

    @Schema(description = "적립금 사용 금액", example = "0")
    @DecimalMin(value = "0", message = "적립금 사용 금액은 0 이상이어야 합니다")
    private BigDecimal pointAmount = BigDecimal.ZERO;
}
