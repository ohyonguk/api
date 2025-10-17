package com.vibepay.dto.response.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("OrderResponse")
@Getter
@Setter
@ToString
@Schema(description = "주문 응답")
public class OrderResponse {

    @Schema(description = "주문 ID", example = "1")
    private Long id;

    @Schema(description = "회원 ID", example = "1")
    private Long memberId;

    @Schema(description = "주문번호", example = "ORD20251016101530001234")
    private String orderNumber;

    @Schema(description = "상품명", example = "스마트폰")
    private String productName;

    @Schema(description = "상품 가격", example = "500000")
    private BigDecimal productPrice;

    @Schema(description = "수량", example = "1")
    private Integer quantity;

    @Schema(description = "총 금액", example = "500000")
    private BigDecimal totalAmount;

    @Schema(description = "배송지 주소", example = "서울특별시 강남구 테헤란로 123")
    private String deliveryAddress;

    @Schema(description = "배송지 연락처", example = "010-1234-5678")
    private String deliveryPhone;

    @Schema(description = "주문 상태 (PENDING, COMPLETED, CANCELLED)", example = "PENDING")
    private String status;

    @Schema(description = "주문 생성일시", example = "2025-10-16T10:15:30")
    private LocalDateTime createdAt;

    @Schema(description = "주문 수정일시", example = "2025-10-16T10:15:30")
    private LocalDateTime updatedAt;
}
