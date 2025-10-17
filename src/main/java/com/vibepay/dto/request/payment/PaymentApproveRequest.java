package com.vibepay.dto.request.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

/**
 * 결제 승인 Request DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PaymentApproveRequest")
@Getter
@Setter
@ToString
public class PaymentApproveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "결제 ID", example = "1", required = true)
    @NotNull(message = "결제 ID는 필수입니다")
    @Positive(message = "결제 ID는 양수여야 합니다")
    private Long paymentId;

    @Schema(description = "PG사 거래 ID", example = "INI_202510160001", required = true)
    @NotBlank(message = "PG사 거래 ID는 필수입니다")
    private String pgTransactionId;

    @Schema(description = "PG사 승인 번호", example = "12345678")
    private String pgApprovalNumber;
}
