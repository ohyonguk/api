package com.vibepay.service.point;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.point.PointChargeRequest;
import com.vibepay.dto.request.point.PointRefundRequest;
import com.vibepay.dto.response.point.PointBalanceResponse;
import com.vibepay.dto.response.point.PointTransactionListResponse;
import com.vibepay.dto.response.point.PointTransactionResponse;
import com.vibepay.entity.Point;
import com.vibepay.exception.BusinessException;
import com.vibepay.repository.point.PointMapper;
import com.vibepay.repository.point.PointTrxMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * PointService 테스트
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PointService 테스트")
class PointServiceImplTest {

    @Mock
    private PointMapper pointMapper;

    @Mock
    private PointTrxMapper pointTrxMapper;

    @InjectMocks
    private PointServiceImpl pointService;

    private Long memberId;
    private PointChargeRequest chargeRequest;
    private PointRefundRequest refundRequest;

    @BeforeEach
    void setUp() {
        // Given: 테스트 데이터 준비
        memberId = 1L;

        chargeRequest = new PointChargeRequest();
        chargeRequest.setAmount(new BigDecimal("10000"));
        chargeRequest.setDescription("프로모션 적립금");

        refundRequest = new PointRefundRequest();
        refundRequest.setPaymentId(100L);
        refundRequest.setAmount(new BigDecimal("5000"));
        refundRequest.setReason("주문 취소");
    }

    @Test
    @DisplayName("잔액 조회 성공 - 거래 내역 있음")
    void getBalance_Success_WithTransactions() {
        // Given
        BigDecimal balance = new BigDecimal("50000");
        BigDecimal totalEarned = new BigDecimal("100000");
        BigDecimal totalUsed = new BigDecimal("50000");

        given(pointMapper.findCurrentBalance(memberId)).willReturn(balance);
        given(pointMapper.getTotalEarned(memberId)).willReturn(totalEarned);
        given(pointMapper.getTotalUsed(memberId)).willReturn(totalUsed);

        // When
        PointBalanceResponse result = pointService.getBalance(memberId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getBalance()).isEqualByComparingTo(balance);
        assertThat(result.getTotalEarned()).isEqualByComparingTo(totalEarned);
        assertThat(result.getTotalUsed()).isEqualByComparingTo(totalUsed);

        then(pointMapper).should().findCurrentBalance(memberId);
        then(pointMapper).should().getTotalEarned(memberId);
        then(pointMapper).should().getTotalUsed(memberId);
    }

    @Test
    @DisplayName("잔액 조회 성공 - 거래 내역 없음")
    void getBalance_Success_NoTransactions() {
        // Given
        given(pointMapper.findCurrentBalance(memberId)).willReturn(null);
        given(pointMapper.getTotalEarned(memberId)).willReturn(null);
        given(pointMapper.getTotalUsed(memberId)).willReturn(null);

        // When
        PointBalanceResponse result = pointService.getBalance(memberId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getTotalEarned()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getTotalUsed()).isEqualByComparingTo(BigDecimal.ZERO);

        then(pointMapper).should().findCurrentBalance(memberId);
        then(pointMapper).should().getTotalEarned(memberId);
        then(pointMapper).should().getTotalUsed(memberId);
    }

    @Test
    @DisplayName("적립금 충전 성공 - 첫 충전")
    void charge_Success_FirstCharge() {
        // Given
        given(pointMapper.findCurrentBalanceForUpdate(memberId)).willReturn(null);
        given(pointTrxMapper.insert(any(Point.class))).willReturn(1);

        // When
        pointService.charge(memberId, chargeRequest);

        // Then
        then(pointMapper).should().findCurrentBalanceForUpdate(memberId);
        then(pointTrxMapper).should().insert(argThat(point ->
                point.getMemberId().equals(memberId) &&
                point.getType().equals("CHARGE") &&
                point.getAmount().compareTo(chargeRequest.getAmount()) == 0 &&
                point.getBalance().compareTo(chargeRequest.getAmount()) == 0 &&
                point.getDescription().equals(chargeRequest.getDescription())
        ));
    }

    @Test
    @DisplayName("적립금 충전 성공 - 기존 잔액 있음")
    void charge_Success_WithExistingBalance() {
        // Given
        BigDecimal currentBalance = new BigDecimal("20000");
        BigDecimal expectedNewBalance = currentBalance.add(chargeRequest.getAmount()); // 30000

        given(pointMapper.findCurrentBalanceForUpdate(memberId)).willReturn(currentBalance);
        given(pointTrxMapper.insert(any(Point.class))).willReturn(1);

        // When
        pointService.charge(memberId, chargeRequest);

        // Then
        then(pointMapper).should().findCurrentBalanceForUpdate(memberId);
        then(pointTrxMapper).should().insert(argThat(point ->
                point.getBalance().compareTo(expectedNewBalance) == 0
        ));
    }

    @Test
    @DisplayName("적립금 충전 실패 - 유효하지 않은 금액 (0)")
    void charge_Fail_InvalidAmount_Zero() {
        // Given
        chargeRequest.setAmount(BigDecimal.ZERO);

        // When & Then
        assertThatThrownBy(() -> pointService.charge(memberId, chargeRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_AMOUNT.getCode());

        then(pointMapper).should(never()).findCurrentBalanceForUpdate(anyLong());
        then(pointTrxMapper).should(never()).insert(any(Point.class));
    }

    @Test
    @DisplayName("적립금 충전 실패 - 유효하지 않은 금액 (음수)")
    void charge_Fail_InvalidAmount_Negative() {
        // Given
        chargeRequest.setAmount(new BigDecimal("-1000"));

        // When & Then
        assertThatThrownBy(() -> pointService.charge(memberId, chargeRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_AMOUNT.getCode());

        then(pointMapper).should(never()).findCurrentBalanceForUpdate(anyLong());
        then(pointTrxMapper).should(never()).insert(any(Point.class));
    }

    @Test
    @DisplayName("거래 내역 조회 성공")
    void getTransactions_Success() {
        // Given
        int page = 0;
        int size = 20;
        int offset = page * size;

        PointTransactionResponse transaction1 = new PointTransactionResponse();
        transaction1.setId(1L);
        transaction1.setType("CHARGE");
        transaction1.setAmount(new BigDecimal("10000"));

        PointTransactionResponse transaction2 = new PointTransactionResponse();
        transaction2.setId(2L);
        transaction2.setType("USE");
        transaction2.setAmount(new BigDecimal("-5000"));

        List<PointTransactionResponse> transactions = Arrays.asList(transaction1, transaction2);
        int totalCount = 2;

        given(pointMapper.findTransactionsByMemberId(memberId, offset, size)).willReturn(transactions);
        given(pointMapper.countTransactionsByMemberId(memberId)).willReturn(totalCount);

        // When
        PointTransactionListResponse result = pointService.getTransactions(memberId, page, size);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTransactions()).hasSize(2);
        assertThat(result.getTotalCount()).isEqualTo(totalCount);

        then(pointMapper).should().findTransactionsByMemberId(memberId, offset, size);
        then(pointMapper).should().countTransactionsByMemberId(memberId);
    }

    @Test
    @DisplayName("적립금 환불 성공")
    void refund_Success() {
        // Given
        BigDecimal currentBalance = new BigDecimal("10000");
        BigDecimal expectedNewBalance = currentBalance.add(refundRequest.getAmount()); // 15000

        given(pointMapper.findCurrentBalanceForUpdate(memberId)).willReturn(currentBalance);
        given(pointTrxMapper.insert(any(Point.class))).willReturn(1);

        // When
        pointService.refund(memberId, refundRequest);

        // Then
        then(pointMapper).should().findCurrentBalanceForUpdate(memberId);
        then(pointTrxMapper).should().insert(argThat(point ->
                point.getMemberId().equals(memberId) &&
                point.getType().equals("REFUND") &&
                point.getAmount().compareTo(refundRequest.getAmount()) == 0 &&
                point.getBalance().compareTo(expectedNewBalance) == 0 &&
                point.getDescription().equals(refundRequest.getReason()) &&
                point.getPaymentId().equals(refundRequest.getPaymentId())
        ));
    }

    @Test
    @DisplayName("적립금 환불 실패 - 유효하지 않은 금액")
    void refund_Fail_InvalidAmount() {
        // Given
        refundRequest.setAmount(BigDecimal.ZERO);

        // When & Then
        assertThatThrownBy(() -> pointService.refund(memberId, refundRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_AMOUNT.getCode());

        then(pointMapper).should(never()).findCurrentBalanceForUpdate(anyLong());
        then(pointTrxMapper).should(never()).insert(any(Point.class));
    }

    @Test
    @DisplayName("적립금 사용 성공")
    void use_Success() {
        // Given
        Long paymentId = 200L;
        BigDecimal amount = new BigDecimal("3000");
        String description = "상품 구매";
        BigDecimal currentBalance = new BigDecimal("10000");
        BigDecimal expectedNewBalance = currentBalance.subtract(amount); // 7000

        given(pointMapper.findCurrentBalanceForUpdate(memberId)).willReturn(currentBalance);
        given(pointTrxMapper.insert(any(Point.class))).willReturn(1);

        // When
        pointService.use(memberId, paymentId, amount, description);

        // Then
        then(pointMapper).should().findCurrentBalanceForUpdate(memberId);
        then(pointTrxMapper).should().insert(argThat(point ->
                point.getMemberId().equals(memberId) &&
                point.getType().equals("USE") &&
                point.getAmount().compareTo(amount.negate()) == 0 && // 음수로 저장되는지 확인
                point.getBalance().compareTo(expectedNewBalance) == 0 &&
                point.getDescription().equals(description) &&
                point.getPaymentId().equals(paymentId)
        ));
    }

    @Test
    @DisplayName("적립금 사용 실패 - 잔액 부족")
    void use_Fail_InsufficientPoints() {
        // Given
        Long paymentId = 200L;
        BigDecimal amount = new BigDecimal("15000");
        String description = "상품 구매";
        BigDecimal currentBalance = new BigDecimal("10000"); // 잔액보다 많은 금액 사용 시도

        given(pointMapper.findCurrentBalanceForUpdate(memberId)).willReturn(currentBalance);

        // When & Then
        assertThatThrownBy(() -> pointService.use(memberId, paymentId, amount, description))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INSUFFICIENT_POINTS.getCode());

        then(pointMapper).should().findCurrentBalanceForUpdate(memberId);
        then(pointTrxMapper).should(never()).insert(any(Point.class));
    }

    @Test
    @DisplayName("적립금 사용 실패 - 유효하지 않은 금액")
    void use_Fail_InvalidAmount() {
        // Given
        Long paymentId = 200L;
        BigDecimal amount = BigDecimal.ZERO;
        String description = "상품 구매";

        // When & Then
        assertThatThrownBy(() -> pointService.use(memberId, paymentId, amount, description))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_AMOUNT.getCode());

        then(pointMapper).should(never()).findCurrentBalanceForUpdate(anyLong());
        then(pointTrxMapper).should(never()).insert(any(Point.class));
    }

    @Test
    @DisplayName("적립금 사용 실패 - 잔액 없음 (첫 거래)")
    void use_Fail_NoBalance() {
        // Given
        Long paymentId = 200L;
        BigDecimal amount = new BigDecimal("5000");
        String description = "상품 구매";

        given(pointMapper.findCurrentBalanceForUpdate(memberId)).willReturn(null); // 거래 내역 없음

        // When & Then
        assertThatThrownBy(() -> pointService.use(memberId, paymentId, amount, description))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INSUFFICIENT_POINTS.getCode());

        then(pointMapper).should().findCurrentBalanceForUpdate(memberId);
        then(pointTrxMapper).should(never()).insert(any(Point.class));
    }
}
