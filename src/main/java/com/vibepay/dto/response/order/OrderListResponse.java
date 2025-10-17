package com.vibepay.dto.response.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 주문 목록 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Getter
@Setter
@ToString
@AllArgsConstructor
@Schema(description = "주문 목록 응답")
public class OrderListResponse {

    @Schema(description = "주문 목록")
    private List<OrderResponse> orders;

    @Schema(description = "전체 주문 수", example = "50")
    private int totalCount;

    @Schema(description = "현재 페이지", example = "0")
    private int currentPage;

    @Schema(description = "페이지 크기", example = "20")
    private int pageSize;

    @Schema(description = "전체 페이지 수", example = "3")
    private int totalPages;
}
