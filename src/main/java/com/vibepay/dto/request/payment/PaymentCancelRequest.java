package com.vibepay.dto.request.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

/**
 * 결제 취소 Request DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PaymentCancelRequest")
@Getter
@Setter
@ToString
public class PaymentCancelRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "취소 사유", example = "고객 요청", required = true)
    @NotBlank(message = "취소 사유는 필수입니다")
    @Size(min = 2, max = 200, message = "취소 사유는 2자 이상 200자 이하여야 합니다")
    private String cancelReason;
}
