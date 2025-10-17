package com.vibepay.dto.response.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.util.List;

/**
 * 결제 목록 Response DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PaymentListResponse")
@Getter
@Setter
@ToString
public class PaymentListResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "결제 목록")
    private List<PaymentResponse> payments;

    @Schema(description = "현재 페이지 번호", example = "0")
    private int currentPage;

    @Schema(description = "페이지 크기", example = "20")
    private int pageSize;

    @Schema(description = "전체 데이터 수", example = "100")
    private long totalElements;

    @Schema(description = "전체 페이지 수", example = "5")
    private int totalPages;

    public PaymentListResponse(List<PaymentResponse> payments, int currentPage, int pageSize, long totalElements) {
        this.payments = payments;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / pageSize);
    }
}
