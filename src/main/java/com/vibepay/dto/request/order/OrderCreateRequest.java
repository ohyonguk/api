package com.vibepay.dto.request.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 주문 생성 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Getter
@Setter
@ToString
@Schema(description = "주문 생성 요청")
public class OrderCreateRequest {

    @Schema(description = "상품명", example = "스마트폰", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "상품명은 필수입니다")
    private String productName;

    @Schema(description = "상품 가격", example = "500000", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "상품 가격은 필수입니다")
    @DecimalMin(value = "100", message = "상품 가격은 100원 이상이어야 합니다")
    private BigDecimal productPrice;

    @Schema(description = "수량", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "수량은 필수입니다")
    @Min(value = 1, message = "수량은 1개 이상이어야 합니다")
    private Integer quantity;

    @Schema(description = "배송지 주소", example = "서울특별시 강남구 테헤란로 123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "배송지 주소는 필수입니다")
    private String deliveryAddress;

    @Schema(description = "배송지 연락처", example = "010-1234-5678", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "배송지 연락처는 필수입니다")
    @Pattern(regexp = "^\\d{2,3}-\\d{3,4}-\\d{4}$", message = "전화번호 형식이 올바르지 않습니다")
    private String deliveryPhone;
}
