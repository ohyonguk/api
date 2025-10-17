package com.vibepay.dto.request.point;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;

/**
 * 적립금 환불 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PointRefundRequest")
@Getter
@Setter
@ToString
public class PointRefundRequest {

    @Schema(description = "결제 ID", example = "1")
    @NotNull(message = "결제 ID는 필수입니다")
    private Long paymentId;

    @Schema(description = "환불 금액", example = "5000")
    @NotNull(message = "환불 금액은 필수입니다")
    @Positive(message = "환불 금액은 0보다 커야 합니다")
    private BigDecimal amount;

    @Schema(description = "환불 사유", example = "주문 취소")
    @NotBlank(message = "환불 사유는 필수입니다")
    private String reason;
}
