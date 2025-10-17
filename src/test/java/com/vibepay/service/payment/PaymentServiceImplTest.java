package com.vibepay.service.payment;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.payment.PaymentApproveRequest;
import com.vibepay.dto.request.payment.PaymentCancelRequest;
import com.vibepay.dto.request.payment.PaymentPrepareRequest;
import com.vibepay.dto.response.order.OrderResponse;
import com.vibepay.dto.response.payment.PaymentListResponse;
import com.vibepay.dto.response.payment.PaymentResponse;
import com.vibepay.entity.Payment;
import com.vibepay.exception.BusinessException;
import com.vibepay.repository.order.OrderMapper;
import com.vibepay.repository.order.OrderTrxMapper;
import com.vibepay.repository.payment.PaymentHistoryTrxMapper;
import com.vibepay.repository.payment.PaymentMapper;
import com.vibepay.repository.payment.PaymentTrxMapper;
import com.vibepay.repository.point.PointTrxMapper;
import com.vibepay.service.payment.pg.PgClientManager;
import com.vibepay.service.payment.pg.dto.PgApproveResponse;
import com.vibepay.service.payment.pg.dto.PgCancelResponse;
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
 * PaymentService 테스트
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService 테스트")
class PaymentServiceImplTest {

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private PaymentTrxMapper paymentTrxMapper;

    @Mock
    private PaymentHistoryTrxMapper paymentHistoryTrxMapper;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderTrxMapper orderTrxMapper;

    @Mock
    private PointTrxMapper pointTrxMapper;

    @Mock
    private PgClientManager pgClientManager;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Long memberId;
    private Long orderId;
    private Long paymentId;
    private PaymentPrepareRequest prepareRequest;
    private PaymentApproveRequest approveRequest;
    private PaymentCancelRequest cancelRequest;
    private OrderResponse orderResponse;
    private PaymentResponse paymentResponse;

    @BeforeEach
    void setUp() {
        // Given: 테스트 데이터 준비
        memberId = 1L;
        orderId = 1L;
        paymentId = 1L;

        prepareRequest = new PaymentPrepareRequest();
        prepareRequest.setOrderId(orderId);
        prepareRequest.setPgType("INICIS");
        prepareRequest.setPaymentMethod("CARD");
        prepareRequest.setPaymentAmount(new BigDecimal("10000"));
        prepareRequest.setPointAmount(BigDecimal.ZERO);

        approveRequest = new PaymentApproveRequest();
        approveRequest.setPaymentId(paymentId);
        approveRequest.setPgTransactionId("INI_TEST_TRANSACTION_ID");
        approveRequest.setPgApprovalNumber("12345678");

        cancelRequest = new PaymentCancelRequest();
        cancelRequest.setCancelReason("고객 요청");

        orderResponse = new OrderResponse();
        orderResponse.setId(orderId);
        orderResponse.setMemberId(memberId);
        orderResponse.setOrderNumber("ORD20251016101530001234");
        orderResponse.setProductName("테스트 상품");
        orderResponse.setTotalAmount(new BigDecimal("10000"));
        orderResponse.setStatus("PENDING");

        paymentResponse = new PaymentResponse();
        paymentResponse.setId(paymentId);
        paymentResponse.setOrderId(orderId);
        paymentResponse.setMemberId(memberId);
        paymentResponse.setPgType("INICIS");
        paymentResponse.setPaymentMethod("CARD");
        paymentResponse.setPaymentAmount(new BigDecimal("10000"));
        paymentResponse.setPointAmount(BigDecimal.ZERO);
        paymentResponse.setTotalAmount(new BigDecimal("10000"));
        paymentResponse.setStatus("PREPARED");
        paymentResponse.setPgTransactionId("INI_TEST_TRANSACTION_ID");
        paymentResponse.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("결제 준비 성공")
    void preparePayment_Success() {
        // Given
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));
        given(pgClientManager.prepare(any(Payment.class))).willReturn("INI_TEST_TRANSACTION_ID");
        given(paymentTrxMapper.insertPayment(any(Payment.class))).willAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(paymentId);
            return 1;
        });
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(paymentResponse));

        // When
        PaymentResponse result = paymentService.preparePayment(memberId, prepareRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(paymentId);
        assertThat(result.getOrderId()).isEqualTo(orderId);
        assertThat(result.getMemberId()).isEqualTo(memberId);
        assertThat(result.getPgType()).isEqualTo("INICIS");
        assertThat(result.getStatus()).isEqualTo("PREPARED");
        assertThat(result.getTotalAmount()).isEqualByComparingTo(new BigDecimal("10000"));

        verify(orderMapper).selectOrderById(orderId);
        verify(pgClientManager).prepare(any(Payment.class));
        verify(paymentTrxMapper).insertPayment(any(Payment.class));
        verify(paymentHistoryTrxMapper).insertPaymentHistory(any());
    }

    @Test
    @DisplayName("결제 준비 실패 - 주문을 찾을 수 없음")
    void preparePayment_Fail_OrderNotFound() {
        // Given
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> paymentService.preparePayment(memberId, prepareRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        verify(orderMapper).selectOrderById(orderId);
        verify(paymentTrxMapper, never()).insertPayment(any());
    }

    @Test
    @DisplayName("결제 준비 실패 - 권한 없음 (다른 회원의 주문)")
    void preparePayment_Fail_AccessDenied() {
        // Given
        orderResponse.setMemberId(999L);  // 다른 회원 ID
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));

        // When & Then
        assertThatThrownBy(() -> paymentService.preparePayment(memberId, prepareRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.ACCESS_DENIED.getCode());

        verify(orderMapper).selectOrderById(orderId);
        verify(paymentTrxMapper, never()).insertPayment(any());
    }

    @Test
    @DisplayName("결제 준비 실패 - 잘못된 주문 상태")
    void preparePayment_Fail_InvalidOrderStatus() {
        // Given
        orderResponse.setStatus("COMPLETED");  // 이미 완료된 주문
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));

        // When & Then
        assertThatThrownBy(() -> paymentService.preparePayment(memberId, prepareRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.BUSINESS_ERROR.getCode());

        verify(orderMapper).selectOrderById(orderId);
        verify(paymentTrxMapper, never()).insertPayment(any());
    }

    @Test
    @DisplayName("결제 준비 실패 - 금액 불일치")
    void preparePayment_Fail_AmountMismatch() {
        // Given
        orderResponse.setTotalAmount(new BigDecimal("20000"));  // 주문 금액과 결제 금액 불일치
        given(orderMapper.selectOrderById(orderId)).willReturn(Optional.of(orderResponse));

        // When & Then
        assertThatThrownBy(() -> paymentService.preparePayment(memberId, prepareRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_AMOUNT.getCode());

        verify(orderMapper).selectOrderById(orderId);
        verify(paymentTrxMapper, never()).insertPayment(any());
    }

    @Test
    @DisplayName("결제 승인 성공")
    void approvePayment_Success() {
        // Given
        paymentResponse.setStatus("PREPARED");
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(paymentResponse));

        PgApproveResponse pgResponse = PgApproveResponse.builder()
                .success(true)
                .transactionId("INI_TEST_TRANSACTION_ID")
                .approvalNumber("12345678")
                .build();
        given(pgClientManager.approve(any(Payment.class))).willReturn(pgResponse);
        given(pointTrxMapper.selectPointBalance(memberId)).willReturn(new BigDecimal("5000"));

        PaymentResponse approvedResponse = new PaymentResponse();
        approvedResponse.setId(paymentId);
        approvedResponse.setStatus("APPROVED");
        approvedResponse.setPgApprovalNumber("12345678");
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(approvedResponse));

        // When
        PaymentResponse result = paymentService.approvePayment(memberId, approveRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(paymentId);
        assertThat(result.getStatus()).isEqualTo("APPROVED");
        assertThat(result.getPgApprovalNumber()).isEqualTo("12345678");

        verify(paymentMapper, times(2)).selectPaymentById(paymentId);
        verify(pgClientManager).approve(any(Payment.class));
        verify(paymentTrxMapper).updatePaymentApproval(eq(paymentId), anyString(), anyString(), eq("APPROVED"));
        verify(orderTrxMapper).updateOrderStatus(orderId, "COMPLETED");
        verify(paymentHistoryTrxMapper).insertPaymentHistory(any());
    }

    @Test
    @DisplayName("결제 승인 실패 - 결제를 찾을 수 없음")
    void approvePayment_Fail_PaymentNotFound() {
        // Given
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> paymentService.approvePayment(memberId, approveRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        verify(paymentMapper).selectPaymentById(paymentId);
        verify(pgClientManager, never()).approve(any());
    }

    @Test
    @DisplayName("결제 승인 실패 - 권한 없음")
    void approvePayment_Fail_AccessDenied() {
        // Given
        paymentResponse.setMemberId(999L);  // 다른 회원 ID
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(paymentResponse));

        // When & Then
        assertThatThrownBy(() -> paymentService.approvePayment(memberId, approveRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.ACCESS_DENIED.getCode());

        verify(paymentMapper).selectPaymentById(paymentId);
        verify(pgClientManager, never()).approve(any());
    }

    @Test
    @DisplayName("결제 취소 성공")
    void cancelPayment_Success() {
        // Given
        paymentResponse.setStatus("APPROVED");
        paymentResponse.setPgApprovalNumber("12345678");
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(paymentResponse));

        PgCancelResponse pgResponse = PgCancelResponse.builder()
                .success(true)
                .transactionId("INI_TEST_TRANSACTION_ID")
                .cancelNumber("CANCEL_12345")
                .build();
        given(pgClientManager.cancel(any(Payment.class), anyString())).willReturn(pgResponse);

        PaymentResponse cancelledResponse = new PaymentResponse();
        cancelledResponse.setId(paymentId);
        cancelledResponse.setStatus("CANCELLED");
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(cancelledResponse));

        // When
        PaymentResponse result = paymentService.cancelPayment(memberId, paymentId, cancelRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(paymentId);
        assertThat(result.getStatus()).isEqualTo("CANCELLED");

        verify(paymentMapper, times(2)).selectPaymentById(paymentId);
        verify(pgClientManager).cancel(any(Payment.class), eq("고객 요청"));
        verify(paymentTrxMapper).updatePaymentCancel(paymentId, "CANCELLED");
        verify(orderTrxMapper).updateOrderStatus(orderId, "CANCELLED");
        verify(paymentHistoryTrxMapper).insertPaymentHistory(any());
    }

    @Test
    @DisplayName("결제 취소 실패 - 취소 불가능한 상태")
    void cancelPayment_Fail_NotCancelable() {
        // Given
        paymentResponse.setStatus("PREPARED");  // 승인되지 않은 결제
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(paymentResponse));

        // When & Then
        assertThatThrownBy(() -> paymentService.cancelPayment(memberId, paymentId, cancelRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.ORDER_NOT_CANCELABLE.getCode());

        verify(paymentMapper).selectPaymentById(paymentId);
        verify(pgClientManager, never()).cancel(any(), anyString());
    }

    @Test
    @DisplayName("결제 조회 성공")
    void getPayment_Success() {
        // Given
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.of(paymentResponse));

        // When
        PaymentResponse result = paymentService.getPayment(paymentId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(paymentId);
        assertThat(result.getMemberId()).isEqualTo(memberId);

        verify(paymentMapper).selectPaymentById(paymentId);
    }

    @Test
    @DisplayName("결제 조회 실패 - 결제를 찾을 수 없음")
    void getPayment_Fail_NotFound() {
        // Given
        given(paymentMapper.selectPaymentById(paymentId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> paymentService.getPayment(paymentId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        verify(paymentMapper).selectPaymentById(paymentId);
    }

    @Test
    @DisplayName("내 결제 목록 조회 성공")
    void getMyPayments_Success() {
        // Given
        int page = 0;
        int size = 20;
        int offset = 0;

        PaymentResponse payment1 = new PaymentResponse();
        payment1.setId(1L);
        payment1.setMemberId(memberId);

        PaymentResponse payment2 = new PaymentResponse();
        payment2.setId(2L);
        payment2.setMemberId(memberId);

        List<PaymentResponse> payments = Arrays.asList(payment1, payment2);
        long totalElements = 2L;

        given(paymentMapper.selectPaymentsByMemberId(memberId, offset, size)).willReturn(payments);
        given(paymentMapper.countPaymentsByMemberId(memberId)).willReturn(totalElements);

        // When
        PaymentListResponse result = paymentService.getMyPayments(memberId, page, size);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getPayments()).hasSize(2);
        assertThat(result.getCurrentPage()).isEqualTo(page);
        assertThat(result.getPageSize()).isEqualTo(size);
        assertThat(result.getTotalElements()).isEqualTo(totalElements);
        assertThat(result.getTotalPages()).isEqualTo(1);

        verify(paymentMapper).selectPaymentsByMemberId(memberId, offset, size);
        verify(paymentMapper).countPaymentsByMemberId(memberId);
    }
}
