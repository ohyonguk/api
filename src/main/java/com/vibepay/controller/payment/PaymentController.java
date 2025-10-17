package com.vibepay.controller.payment;

import com.vibepay.dto.request.payment.PaymentApproveRequest;
import com.vibepay.dto.request.payment.PaymentCancelRequest;
import com.vibepay.dto.request.payment.PaymentPrepareRequest;
import com.vibepay.dto.response.ApiResponse;
import com.vibepay.dto.response.payment.PaymentListResponse;
import com.vibepay.dto.response.payment.PaymentResponse;
import com.vibepay.security.UserPrincipal;
import com.vibepay.service.payment.PaymentService;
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
 * 결제 관리 컨트롤러
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "결제 관리", description = "결제 준비, 승인, 취소, 조회 API")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 결제 준비
     */
    @Operation(summary = "결제 준비", description = "주문에 대한 결제를 준비하고 PG사 거래 ID를 생성합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "결제 준비 성공",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (주문 상태 오류, 금액 불일치 등)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "권한 없음 (본인 주문이 아님)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "주문을 찾을 수 없음"
            )
    })
    @PostMapping("/prepare")
    public ApiResponse<PaymentResponse> preparePayment(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody @Valid PaymentPrepareRequest request) {
        log.info("결제 준비 요청: memberId={}, orderId={}, pgType={}",
                principal.getMemberId(), request.getOrderId(), request.getPgType());
        PaymentResponse response = paymentService.preparePayment(principal.getMemberId(), request);
        return ApiResponse.success(response);
    }

    /**
     * 결제 승인
     */
    @Operation(summary = "결제 승인", description = "PG사 결제를 승인하고 주문을 완료 처리합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "결제 승인 성공",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (결제 상태 오류, PG 승인 실패 등)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "권한 없음 (본인 결제가 아님)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "결제를 찾을 수 없음"
            )
    })
    @PostMapping("/approve")
    public ApiResponse<PaymentResponse> approvePayment(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody @Valid PaymentApproveRequest request) {
        log.info("결제 승인 요청: memberId={}, paymentId={}, pgTransactionId={}",
                principal.getMemberId(), request.getPaymentId(), request.getPgTransactionId());
        PaymentResponse response = paymentService.approvePayment(principal.getMemberId(), request);
        return ApiResponse.success(response);
    }

    /**
     * 결제 취소
     */
    @Operation(summary = "결제 취소", description = "승인된 결제를 취소하고 주문을 취소 처리합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "결제 취소 성공",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (취소 불가능한 상태, PG 취소 실패 등)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "권한 없음 (본인 결제가 아님)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "결제를 찾을 수 없음"
            )
    })
    @PostMapping("/{paymentId}/cancel")
    public ApiResponse<PaymentResponse> cancelPayment(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "결제 ID", example = "1")
            @PathVariable Long paymentId,
            @RequestBody @Valid PaymentCancelRequest request) {
        log.info("결제 취소 요청: memberId={}, paymentId={}, reason={}",
                principal.getMemberId(), paymentId, request.getCancelReason());
        PaymentResponse response = paymentService.cancelPayment(principal.getMemberId(), paymentId, request);
        return ApiResponse.success(response);
    }

    /**
     * 결제 상세 조회
     */
    @Operation(summary = "결제 상세 조회", description = "결제 ID로 결제 상세 정보를 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "결제를 찾을 수 없음"
            )
    })
    @GetMapping("/{paymentId}")
    public ApiResponse<PaymentResponse> getPayment(
            @Parameter(description = "결제 ID", example = "1")
            @PathVariable Long paymentId) {
        log.info("결제 조회 요청: paymentId={}", paymentId);
        PaymentResponse response = paymentService.getPayment(paymentId);
        return ApiResponse.success(response);
    }

    /**
     * 내 결제 목록 조회
     */
    @Operation(summary = "내 결제 목록 조회", description = "로그인한 회원의 결제 목록을 페이징 처리하여 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = PaymentListResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping
    public ApiResponse<PaymentListResponse> getMyPayments(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        log.info("결제 목록 조회 요청: memberId={}, page={}, size={}",
                principal.getMemberId(), page, size);
        PaymentListResponse response = paymentService.getMyPayments(principal.getMemberId(), page, size);
        return ApiResponse.success(response);
    }
}
