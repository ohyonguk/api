package com.vibepay.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 결제 Response DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PaymentResponse")
@Getter
@Setter
@ToString
public class PaymentResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "결제 ID", example = "1")
    private Long id;

    @Schema(description = "주문 ID", example = "1")
    private Long orderId;

    @Schema(description = "회원 ID", example = "1")
    private Long memberId;

    @Schema(description = "PG사 유형", example = "INICIS")
    private String pgType;

    @Schema(description = "결제 수단", example = "CARD")
    private String paymentMethod;

    @Schema(description = "결제 금액", example = "10000")
    private BigDecimal paymentAmount;

    @Schema(description = "적립금 사용 금액", example = "0")
    private BigDecimal pointAmount;

    @Schema(description = "총 결제 금액", example = "10000")
    private BigDecimal totalAmount;

    @Schema(description = "결제 상태", example = "APPROVED")
    private String status;

    @Schema(description = "PG사 거래 ID", example = "INI_202510160001")
    private String pgTransactionId;

    @Schema(description = "PG사 승인 번호", example = "12345678")
    private String pgApprovalNumber;

    @Schema(description = "에러 코드", example = "")
    private String errorCode;

    @Schema(description = "에러 메시지", example = "")
    private String errorMessage;

    @Schema(description = "결제 준비 일시", example = "2025-10-16T10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime preparedAt;

    @Schema(description = "결제 승인 일시", example = "2025-10-16T10:01:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime approvedAt;

    @Schema(description = "결제 취소 일시", example = "2025-10-16T10:02:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime cancelledAt;

    @Schema(description = "생성 일시", example = "2025-10-16T10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "수정 일시", example = "2025-10-16T10:01:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
