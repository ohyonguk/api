package com.vibepay.service.order;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.order.OrderCreateRequest;
import com.vibepay.dto.response.order.OrderListResponse;
import com.vibepay.dto.response.order.OrderResponse;
import com.vibepay.entity.Order;
import com.vibepay.exception.BusinessException;
import com.vibepay.repository.order.OrderMapper;
import com.vibepay.repository.order.OrderTrxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * 주문 서비스 구현 클래스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderTrxMapper orderTrxMapper;
    private final Random random = new Random();

    /**
     * 주문 생성
     * - 주문 금액 검증 (100원 이상)
     * - 주문번호 자동 생성
     * - 총 금액 계산
     */
    @Override
    @Transactional
    public OrderResponse createOrder(Long memberId, OrderCreateRequest request) {
        log.info("주문 생성 시작: memberId={}, productName={}", memberId, request.getProductName());

        // 총 금액 계산
        BigDecimal totalAmount = request.getProductPrice().multiply(new BigDecimal(request.getQuantity()));

        // 최소 주문 금액 검증
        if (totalAmount.compareTo(new BigDecimal("100")) <= 0) {
            log.warn("최소 주문 금액 미달: totalAmount={}", totalAmount);
            throw new BusinessException(ResponseCode.INVALID_AMOUNT);
        }

        // 주문번호 생성
        String orderNumber = generateOrderNumber();

        // 주문 엔티티 생성
        Order order = new Order();
        order.setMemberId(memberId);
        order.setOrderNumber(orderNumber);
        order.setProductName(request.getProductName());
        order.setProductPrice(request.getProductPrice());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setDeliveryPhone(request.getDeliveryPhone());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        // DB 저장
        int insertedRows = orderTrxMapper.insertOrder(order);
        if (insertedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("주문 생성 완료: orderId={}, orderNumber={}, totalAmount={}",
                order.getId(), orderNumber, totalAmount);

        // 생성된 주문 조회 및 반환
        return orderMapper.selectOrderById(order.getId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    /**
     * 주문 상세 조회
     */
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        log.debug("주문 조회: orderId={}", orderId);

        return orderMapper.selectOrderById(orderId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    /**
     * 내 주문 목록 조회 (페이징)
     */
    @Override
    @Transactional(readOnly = true)
    public OrderListResponse getMyOrders(Long memberId, int page, int size) {
        log.debug("주문 목록 조회: memberId={}, page={}, size={}", memberId, page, size);

        // 페이징 계산
        int offset = page * size;

        // 주문 목록 조회
        List<OrderResponse> orders = orderMapper.selectOrdersByMemberId(memberId, size, offset);
        int totalCount = orderMapper.countOrdersByMemberId(memberId);

        // 총 페이지 수 계산
        int totalPages = (int) Math.ceil((double) totalCount / size);

        return new OrderListResponse(orders, totalCount, page, size, totalPages);
    }

    /**
     * 주문 취소
     * - 주문 소유권 확인
     * - 주문 상태를 CANCELLED로 변경
     */
    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long memberId) {
        log.info("주문 취소 시작: orderId={}, memberId={}", orderId, memberId);

        // 주문 조회
        OrderResponse order = orderMapper.selectOrderById(orderId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 주문 소유권 확인
        if (!order.getMemberId().equals(memberId)) {
            log.warn("주문 소유권 불일치: orderId={}, requestMemberId={}, orderMemberId={}",
                    orderId, memberId, order.getMemberId());
            throw new BusinessException(ResponseCode.ACCESS_DENIED);
        }

        // 이미 취소된 주문인지 확인
        if ("CANCELLED".equals(order.getStatus())) {
            log.warn("이미 취소된 주문: orderId={}", orderId);
            throw new BusinessException(ResponseCode.ORDER_NOT_CANCELABLE);
        }

        // 주문 상태 변경
        int updatedRows = orderTrxMapper.updateOrderStatus(orderId, "CANCELLED");
        if (updatedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("주문 취소 완료: orderId={}", orderId);
    }

    /**
     * 주문번호 생성
     * 형식: ORD + yyyyMMddHHmmss + 랜덤4자리
     * 예: ORD20251016101530001234
     */
    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomDigits = String.format("%04d", random.nextInt(10000));
        String orderNumber = "ORD" + timestamp + randomDigits;

        // 중복 체크 (만약 중복이면 재생성)
        if (orderMapper.existsByOrderNumber(orderNumber)) {
            log.warn("주문번호 중복 발생, 재생성: {}", orderNumber);
            return generateOrderNumber();
        }

        return orderNumber;
    }
}
