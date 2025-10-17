package com.vibepay.controller.point;

import com.vibepay.dto.request.point.PointChargeRequest;
import com.vibepay.dto.request.point.PointRefundRequest;
import com.vibepay.dto.response.ApiResponse;
import com.vibepay.dto.response.point.PointBalanceResponse;
import com.vibepay.dto.response.point.PointTransactionListResponse;
import com.vibepay.security.UserPrincipal;
import com.vibepay.service.point.PointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 적립금 관리 컨트롤러
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@RestController
@RequestMapping("/api/v1/points")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "적립금 관리", description = "적립금 잔액 조회, 충전, 거래 내역 조회, 환불 API")
public class PointController {

    private final PointService pointService;

    /**
     * 적립금 잔액 조회
     */
    @Operation(summary = "적립금 잔액 조회", description = "현재 적립금 잔액과 총 적립/사용 금액을 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = PointBalanceResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/balance")
    public ApiResponse<PointBalanceResponse> getBalance(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        log.info("적립금 잔액 조회 요청: memberId={}", principal.getMemberId());
        PointBalanceResponse response = pointService.getBalance(principal.getMemberId());
        return ApiResponse.success(response);
    }

    /**
     * 적립금 충전
     */
    @Operation(summary = "적립금 충전", description = "적립금을 충전합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "충전 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (유효성 검사 실패)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PostMapping("/charge")
    public ApiResponse<Void> charge(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody @Valid PointChargeRequest request) {
        log.info("적립금 충전 요청: memberId={}, amount={}", principal.getMemberId(), request.getAmount());
        pointService.charge(principal.getMemberId(), request);
        return ApiResponse.success();
    }

    /**
     * 적립금 거래 내역 조회
     */
    @Operation(summary = "적립금 거래 내역 조회", description = "적립금 거래 내역을 페이징 처리하여 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = PointTransactionListResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/transactions")
    public ApiResponse<PointTransactionListResponse> getTransactions(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        log.info("적립금 거래 내역 조회 요청: memberId={}, page={}, size={}",
                principal.getMemberId(), page, size);
        PointTransactionListResponse response = pointService.getTransactions(principal.getMemberId(), page, size);
        return ApiResponse.success(response);
    }

    /**
     * 적립금 환불
     */
    @Operation(summary = "적립금 환불", description = "결제 취소 시 사용한 적립금을 환불합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "환불 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (유효성 검사 실패)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PostMapping("/refund")
    public ApiResponse<Void> refund(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody @Valid PointRefundRequest request) {
        log.info("적립금 환불 요청: memberId={}, paymentId={}, amount={}",
                principal.getMemberId(), request.getPaymentId(), request.getAmount());
        pointService.refund(principal.getMemberId(), request);
        return ApiResponse.success();
    }
}
