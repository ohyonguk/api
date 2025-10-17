package com.vibepay.service.order;

import com.vibepay.dto.request.order.OrderCreateRequest;
import com.vibepay.dto.response.order.OrderListResponse;
import com.vibepay.dto.response.order.OrderResponse;

/**
 * 주문 서비스 인터페이스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
public interface OrderService {

    /**
     * 주문 생성
     *
     * @param memberId 회원 ID
     * @param request 주문 생성 요청
     * @return 생성된 주문 정보
     */
    OrderResponse createOrder(Long memberId, OrderCreateRequest request);

    /**
     * 주문 상세 조회
     *
     * @param orderId 주문 ID
     * @return 주문 상세 정보
     */
    OrderResponse getOrder(Long orderId);

    /**
     * 내 주문 목록 조회 (페이징)
     *
     * @param memberId 회원 ID
     * @param page 페이지 번호
     * @param size 페이지 크기
     * @return 주문 목록
     */
    OrderListResponse getMyOrders(Long memberId, int page, int size);

    /**
     * 주문 취소
     *
     * @param orderId 주문 ID
     * @param memberId 회원 ID (권한 확인용)
     */
    void cancelOrder(Long orderId, Long memberId);
}
