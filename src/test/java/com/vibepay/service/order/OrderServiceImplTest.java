package com.vibepay.service.order;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.order.OrderCreateRequest;
import com.vibepay.dto.response.order.OrderListResponse;
import com.vibepay.dto.response.order.OrderResponse;
import com.vibepay.entity.Order;
import com.vibepay.exception.BusinessException;
import com.vibepay.repository.order.OrderMapper;
import com.vibepay.repository.order.OrderTrxMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * OrderService 테스트
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService 테스트")
class OrderServiceImplTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderTrxMapper orderTrxMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Long memberId;
    private OrderCreateRequest createRequest;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {
        // Given: 테스트 데이터 준비
        memberId = 1L;

        createRequest = new OrderCreateRequest();
        createRequest.setProductName("스마트폰");
        createRequest.setProductPrice(new BigDecimal("500000"));
        createRequest.setQuantity(1);
        createRequest.setDeliveryAddress("서울특별시 강남구 테헤란로 123");
        createRequest.setDeliveryPhone("010-1234-5678");

        orderResponse = new OrderResponse();
        orderResponse.setId(1L);
        orderResponse.setMemberId(memberId);
        orderResponse.setOrderNumber("ORD20251016101530001234");
        orderResponse.setProductName("스마트폰");
        orderResponse.setProductPrice(new BigDecimal("500000"));
        orderResponse.setQuantity(1);
        orderResponse.setTotalAmount(new BigDecimal("500000"));
        orderResponse.setDeliveryAddress("서울특별시 강남구 테헤란로 123");
        orderResponse.setDeliveryPhone("010-1234-5678");
        orderResponse.setStatus("PENDING");
        orderResponse.setCreatedAt(LocalDateTime.now());
        orderResponse.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("주문 생성 성공")
    void createOrder_Success() {
        // Given
        given(orderMapper.existsByOrderNumber(anyString())).willReturn(false);
        given(orderTrxMapper.insertOrder(any(Order.class))).willAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return 1;
        });
        given(orderMapper.selectOrderById(1L)).willReturn(Optional.of(orderResponse));

        // When
        OrderResponse result = orderService.createOrder(memberId, createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getMemberId()).isEqualTo(memberId);
        assertThat(result.getProductName()).isEqualTo("스마트폰");
        assertThat(result.getTotalAmount()).isEqualByComparingTo(new BigDecimal("500000"));
        assertThat(result.getStatus()).isEqualTo("PENDING");

        then(orderMapper).should().existsByOrderNumber(anyString());
        then(orderTrxMapper).should().insertOrder(argThat(order ->
                order.getMemberId().equals(memberId) &&
                order.getProductName().equals("스마트폰") &&
                order.getQuantity() == 1 &&
                order.getTotalAmount().compareTo(new BigDecimal("500000")) == 0 &&
                order.getStatus().equals("PENDING") &&
                order.getOrderNumber().startsWith("ORD")
        ));
        then(orderMapper).should().selectOrderById(1L);
    }

    @Test
    @DisplayName("주문 생성 성공 - 수량 여러 개")
    void createOrder_Success_MultipleQuantity() {
        // Given
        createRequest.setQuantity(2);
        BigDecimal expectedTotalAmount = new BigDecimal("1000000"); // 500000 * 2

        orderResponse.setQuantity(2);
        orderResponse.setTotalAmount(expectedTotalAmount);

        given(orderMapper.existsByOrderNumber(anyString())).willReturn(false);
        given(orderTrxMapper.insertOrder(any(Order.class))).willAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return 1;
        });
        given(orderMapper.selectOrderById(1L)).willReturn(Optional.of(orderResponse));

        // When
        OrderResponse result = orderService.createOrder(memberId, createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getTotalAmount()).isEqualByComparingTo(expectedTotalAmount);

        then(orderTrxMapper).should().insertOrder(argThat(order ->
                order.getQuantity() == 2 &&
                order.getTotalAmount().compareTo(expectedTotalAmount) == 0
        ));
    }

    @Test
    @DisplayName("주문 생성 실패 - 최소 주문 금액 미달 (100원 이하)")
    void createOrder_Fail_MinimumAmount() {
        // Given
        createRequest.setProductPrice(new BigDecimal("50"));
        createRequest.setQuantity(1);

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(memberId, createRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_AMOUNT.getCode());

        then(orderMapper).should(never()).existsByOrderNumber(anyString());
        then(orderTrxMapper).should(never()).insertOrder(any(Order.class));
    }

    @Test
    @DisplayName("주문 생성 실패 - DB 저장 실패")
    void createOrder_Fail_DatabaseError() {
        // Given
        given(orderMapper.existsByOrderNumber(anyString())).willReturn(false);
        given(orderTrxMapper.insertOrder(any(Order.class))).willReturn(0);

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(memberId, createRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATABASE_ERROR.getCode());

        then(orderMapper).should().existsByOrderNumber(anyString());
        then(orderTrxMapper).should().insertOrder(any(Order.class));
    }

    @Test
    @DisplayName("주문 조회 성공")
    void getOrder_Success() {
        // Given
        Long orderId = 1L;
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));

        // When
        OrderResponse result = orderService.getOrder(orderId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(orderId);
        assertThat(result.getOrderNumber()).isEqualTo("ORD20251016101530001234");

        then(orderMapper).should().selectOrderById(orderId);
    }

    @Test
    @DisplayName("주문 조회 실패 - 존재하지 않는 주문")
    void getOrder_Fail_NotFound() {
        // Given
        Long orderId = 999L;
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.getOrder(orderId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        then(orderMapper).should().selectOrderById(orderId);
    }

    @Test
    @DisplayName("내 주문 목록 조회 성공")
    void getMyOrders_Success() {
        // Given
        int page = 0;
        int size = 20;
        int offset = page * size;

        OrderResponse order1 = new OrderResponse();
        order1.setId(1L);
        order1.setOrderNumber("ORD20251016101530001234");

        OrderResponse order2 = new OrderResponse();
        order2.setId(2L);
        order2.setOrderNumber("ORD20251016102000005678");

        List<OrderResponse> orders = Arrays.asList(order1, order2);
        int totalCount = 2;

        given(orderMapper.selectOrdersByMemberId(memberId, size, offset)).willReturn(orders);
        given(orderMapper.countOrdersByMemberId(memberId)).willReturn(totalCount);

        // When
        OrderListResponse result = orderService.getMyOrders(memberId, page, size);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getOrders()).hasSize(2);
        assertThat(result.getTotalCount()).isEqualTo(totalCount);
        assertThat(result.getCurrentPage()).isEqualTo(page);
        assertThat(result.getPageSize()).isEqualTo(size);
        assertThat(result.getTotalPages()).isEqualTo(1);

        then(orderMapper).should().selectOrdersByMemberId(memberId, size, offset);
        then(orderMapper).should().countOrdersByMemberId(memberId);
    }

    @Test
    @DisplayName("내 주문 목록 조회 성공 - 페이징 계산 확인")
    void getMyOrders_Success_PagingCalculation() {
        // Given
        int page = 1;
        int size = 20;
        int offset = page * size;
        int totalCount = 50;
        int expectedTotalPages = 3; // 50 / 20 = 2.5 -> 올림 3

        given(orderMapper.selectOrdersByMemberId(memberId, size, offset)).willReturn(Arrays.asList());
        given(orderMapper.countOrdersByMemberId(memberId)).willReturn(totalCount);

        // When
        OrderListResponse result = orderService.getMyOrders(memberId, page, size);

        // Then
        assertThat(result.getTotalPages()).isEqualTo(expectedTotalPages);
        assertThat(result.getCurrentPage()).isEqualTo(page);
    }

    @Test
    @DisplayName("주문 취소 성공")
    void cancelOrder_Success() {
        // Given
        Long orderId = 1L;
        orderResponse.setStatus("PENDING");

        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));
        given(orderTrxMapper.updateOrderStatus(orderId, "CANCELLED")).willReturn(1);

        // When
        orderService.cancelOrder(orderId, memberId);

        // Then
        then(orderMapper).should().selectOrderById(orderId);
        then(orderTrxMapper).should().updateOrderStatus(orderId, "CANCELLED");
    }

    @Test
    @DisplayName("주문 취소 실패 - 존재하지 않는 주문")
    void cancelOrder_Fail_NotFound() {
        // Given
        Long orderId = 999L;
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(orderId, memberId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        then(orderMapper).should().selectOrderById(orderId);
        then(orderTrxMapper).should(never()).updateOrderStatus(anyLong(), anyString());
    }

    @Test
    @DisplayName("주문 취소 실패 - 권한 없음 (다른 회원의 주문)")
    void cancelOrder_Fail_AccessDenied() {
        // Given
        Long orderId = 1L;
        Long otherMemberId = 2L;
        orderResponse.setMemberId(otherMemberId);

        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(orderId, memberId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.ACCESS_DENIED.getCode());

        then(orderMapper).should().selectOrderById(orderId);
        then(orderTrxMapper).should(never()).updateOrderStatus(anyLong(), anyString());
    }

    @Test
    @DisplayName("주문 취소 실패 - 이미 취소된 주문")
    void cancelOrder_Fail_AlreadyCancelled() {
        // Given
        Long orderId = 1L;
        orderResponse.setStatus("CANCELLED");

        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(orderId, memberId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.ORDER_NOT_CANCELABLE.getCode());

        then(orderMapper).should().selectOrderById(orderId);
        then(orderTrxMapper).should(never()).updateOrderStatus(anyLong(), anyString());
    }

    @Test
    @DisplayName("주문 취소 실패 - DB 업데이트 실패")
    void cancelOrder_Fail_DatabaseError() {
        // Given
        Long orderId = 1L;
        orderResponse.setStatus("PENDING");

        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));
        given(orderTrxMapper.updateOrderStatus(orderId, "CANCELLED")).willReturn(0);

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(orderId, memberId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATABASE_ERROR.getCode());

        then(orderMapper).should().selectOrderById(orderId);
        then(orderTrxMapper).should().updateOrderStatus(orderId, "CANCELLED");
    }
}
