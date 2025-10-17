package com.vibepay.dto.response.point;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.util.List;

/**
 * 적립금 거래 목록 응답 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Alias("PointTransactionListResponse")
@Getter
@Setter
@ToString
public class PointTransactionListResponse {

    @Schema(description = "거래 목록")
    private List<PointTransactionResponse> transactions;

    @Schema(description = "총 거래 건수", example = "25")
    private Integer totalCount;
}
