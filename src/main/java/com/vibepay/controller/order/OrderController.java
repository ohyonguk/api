package com.vibepay.controller.order;

import com.vibepay.dto.request.order.OrderCreateRequest;
import com.vibepay.dto.response.ApiResponse;
import com.vibepay.dto.response.order.OrderListResponse;
import com.vibepay.dto.response.order.OrderResponse;
import com.vibepay.security.UserPrincipal;
import com.vibepay.service.order.OrderService;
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
 * 주문 관리 컨트롤러
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@RestController
@RequestMapping("/api/v1/orders")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "주문 관리", description = "주문 생성, 조회, 목록 조회, 취소 API")
public class OrderController {

    private final OrderService orderService;

    /**
     * 주문 생성
     */
    @Operation(summary = "주문 생성", description = "새로운 주문을 생성합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "주문 생성 성공",
                    content = @Content(schema = @Schema(implementation = OrderResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (유효성 검사 실패 또는 최소 주문 금액 미달)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PostMapping
    public ApiResponse<OrderResponse> createOrder(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody @Valid OrderCreateRequest request) {
        log.info("주문 생성 요청: memberId={}, productName={}", principal.getMemberId(), request.getProductName());
        OrderResponse response = orderService.createOrder(principal.getMemberId(), request);
        return ApiResponse.success(response);
    }

    /**
     * 주문 상세 조회
     */
    @Operation(summary = "주문 상세 조회", description = "주문 ID로 주문 상세 정보를 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = OrderResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "주문을 찾을 수 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> getOrder(
            @Parameter(description = "주문 ID", example = "1")
            @PathVariable Long orderId) {
        log.info("주문 상세 조회 요청: orderId={}", orderId);
        OrderResponse response = orderService.getOrder(orderId);
        return ApiResponse.success(response);
    }

    /**
     * 내 주문 목록 조회
     */
    @Operation(summary = "내 주문 목록 조회", description = "로그인한 회원의 주문 목록을 페이징 처리하여 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = OrderListResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping
    public ApiResponse<OrderListResponse> getMyOrders(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        log.info("주문 목록 조회 요청: memberId={}, page={}, size={}",
                principal.getMemberId(), page, size);
        OrderListResponse response = orderService.getMyOrders(principal.getMemberId(), page, size);
        return ApiResponse.success(response);
    }

    /**
     * 주문 취소
     */
    @Operation(summary = "주문 취소", description = "주문을 취소합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "주문 취소 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "취소할 수 없는 주문"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "권한 없음 (본인 주문이 아님)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "주문을 찾을 수 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PutMapping("/{orderId}/cancel")
    public ApiResponse<Void> cancelOrder(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "주문 ID", example = "1")
            @PathVariable Long orderId) {
        log.info("주문 취소 요청: memberId={}, orderId={}", principal.getMemberId(), orderId);
        orderService.cancelOrder(orderId, principal.getMemberId());
        return ApiResponse.success();
    }
}
