package com.vibepay.service.payment.pg;

import com.vibepay.entity.Payment;
import com.vibepay.exception.PaymentException;
import com.vibepay.service.payment.pg.dto.PgApproveResponse;
import com.vibepay.service.payment.pg.dto.PgCancelResponse;
import com.vibepay.service.payment.pg.dto.PgPrepareResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * PG 클라이언트 매니저 테스트
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PG 클라이언트 매니저 테스트")
class PgClientManagerTest {

    @Mock
    private PgClient inicisClient;

    @Mock
    private PgClient nicepayClient;

    private PgClientManager pgClientManager;

    @BeforeEach
    void setUp() {
        Map<String, PgClient> pgClients = new HashMap<>();
        pgClients.put("inicisPaymentService", inicisClient);
        pgClients.put("nicepayPaymentService", nicepayClient);

        when(inicisClient.getPgType()).thenReturn("INICIS");
        when(nicepayClient.getPgType()).thenReturn("NICEPAY");

        pgClientManager = new PgClientManager(pgClients);
    }

    @Test
    @DisplayName("결제 준비 성공 - Inicis")
    void prepare_Success_Inicis() {
        // Given
        Payment payment = createPayment("INICIS");

        PgPrepareResponse response = PgPrepareResponse.builder()
                .success(true)
                .transactionId("INI_TXN_123456")
                .build();

        when(inicisClient.prepare(any())).thenReturn(response);

        // When
        String transactionId = pgClientManager.prepare(payment);

        // Then
        assertThat(transactionId).isEqualTo("INI_TXN_123456");
        verify(inicisClient, times(1)).prepare(any());
    }

    @Test
    @DisplayName("결제 준비 성공 - Nicepay")
    void prepare_Success_Nicepay() {
        // Given
        Payment payment = createPayment("NICEPAY");

        PgPrepareResponse response = PgPrepareResponse.builder()
                .success(true)
                .transactionId("NICE_TXN_123456")
                .build();

        when(nicepayClient.prepare(any())).thenReturn(response);

        // When
        String transactionId = pgClientManager.prepare(payment);

        // Then
        assertThat(transactionId).isEqualTo("NICE_TXN_123456");
        verify(nicepayClient, times(1)).prepare(any());
    }

    @Test
    @DisplayName("결제 준비 실패 - PG 응답 실패")
    void prepare_Fail_PgResponse() {
        // Given
        Payment payment = createPayment("INICIS");

        PgPrepareResponse response = PgPrepareResponse.builder()
                .success(false)
                .errorCode("PG001")
                .errorMessage("준비 실패")
                .build();

        when(inicisClient.prepare(any())).thenReturn(response);

        // When & Then
        assertThatThrownBy(() -> pgClientManager.prepare(payment))
                .isInstanceOf(PaymentException.class);
    }

    @Test
    @DisplayName("결제 준비 실패 - 지원하지 않는 PG 타입")
    void prepare_Fail_InvalidPgType() {
        // Given
        Payment payment = createPayment("INVALID_PG");

        // When & Then
        assertThatThrownBy(() -> pgClientManager.prepare(payment))
                .isInstanceOf(PaymentException.class);
    }

    @Test
    @DisplayName("결제 승인 성공 - Inicis")
    void approve_Success_Inicis() {
        // Given
        Payment payment = createPayment("INICIS");
        payment.setPgTransactionId("INI_TXN_123456");

        PgApproveResponse response = PgApproveResponse.builder()
                .success(true)
                .transactionId("INI_TXN_123456")
                .approvalNumber("APPR_123456")
                .approvedAmount(new BigDecimal("10000"))
                .approvedAt(LocalDateTime.now())
                .build();

        when(inicisClient.approve(any())).thenReturn(response);

        // When
        PgApproveResponse result = pgClientManager.approve(payment);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getApprovalNumber()).isEqualTo("APPR_123456");
        verify(inicisClient, times(1)).approve(any());
    }

    @Test
    @DisplayName("결제 승인 실패 - PG 응답 실패")
    void approve_Fail_PgResponse() {
        // Given
        Payment payment = createPayment("INICIS");
        payment.setPgTransactionId("INI_TXN_123456");

        PgApproveResponse response = PgApproveResponse.builder()
                .success(false)
                .errorCode("PG002")
                .errorMessage("승인 실패")
                .build();

        when(inicisClient.approve(any())).thenReturn(response);

        // When
        PgApproveResponse result = pgClientManager.approve(payment);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorCode()).isEqualTo("PG002");
    }

    @Test
    @DisplayName("결제 취소 성공 - Nicepay")
    void cancel_Success_Nicepay() {
        // Given
        Payment payment = createPayment("NICEPAY");
        payment.setPgTransactionId("NICE_TXN_123456");
        String cancelReason = "고객 요청";

        PgCancelResponse response = PgCancelResponse.builder()
                .success(true)
                .transactionId("NICE_TXN_123456")
                .cancelNumber("CANCEL_123456")
                .canceledAmount(new BigDecimal("10000"))
                .canceledAt(LocalDateTime.now())
                .build();

        when(nicepayClient.cancel(any())).thenReturn(response);

        // When
        PgCancelResponse result = pgClientManager.cancel(payment, cancelReason);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getCancelNumber()).isEqualTo("CANCEL_123456");
        verify(nicepayClient, times(1)).cancel(any());
    }

    @Test
    @DisplayName("결제 취소 실패 - PG 응답 실패")
    void cancel_Fail_PgResponse() {
        // Given
        Payment payment = createPayment("NICEPAY");
        payment.setPgTransactionId("NICE_TXN_123456");
        String cancelReason = "고객 요청";

        PgCancelResponse response = PgCancelResponse.builder()
                .success(false)
                .errorCode("PG003")
                .errorMessage("취소 실패")
                .build();

        when(nicepayClient.cancel(any())).thenReturn(response);

        // When
        PgCancelResponse result = pgClientManager.cancel(payment, cancelReason);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorCode()).isEqualTo("PG003");
    }

    /**
     * 테스트용 Payment 생성
     */
    private Payment createPayment(String pgType) {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setOrderId(100L);
        payment.setMemberId(1L);
        payment.setPgType(pgType);
        payment.setPaymentMethod("CARD");
        payment.setPaymentAmount(new BigDecimal("10000"));
        payment.setPointAmount(BigDecimal.ZERO);
        payment.setTotalAmount(new BigDecimal("10000"));
        payment.setStatus("PREPARED");
        return payment;
    }
}
