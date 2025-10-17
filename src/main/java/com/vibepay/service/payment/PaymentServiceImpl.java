package com.vibepay.service.payment;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.payment.PaymentApproveRequest;
import com.vibepay.dto.request.payment.PaymentCancelRequest;
import com.vibepay.dto.request.payment.PaymentPrepareRequest;
import com.vibepay.dto.response.payment.PaymentListResponse;
import com.vibepay.dto.response.payment.PaymentResponse;
import com.vibepay.entity.Payment;
import com.vibepay.entity.PaymentHistory;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 결제 서비스 구현
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final PaymentTrxMapper paymentTrxMapper;
    private final PaymentHistoryTrxMapper paymentHistoryTrxMapper;
    private final OrderMapper orderMapper;
    private final OrderTrxMapper orderTrxMapper;
    private final PointTrxMapper pointTrxMapper;
    private final PgClientManager pgClientManager;

    @Override
    @Transactional
    public PaymentResponse preparePayment(Long memberId, PaymentPrepareRequest request) {
        log.info("결제 준비 시작: memberId={}, orderId={}", memberId, request.getOrderId());

        // 1. 주문 정보 조회 및 검증
        var order = orderMapper.selectOrderById(request.getOrderId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 주문 소유자 확인
        if (!order.getMemberId().equals(memberId)) {
            throw new BusinessException(ResponseCode.ACCESS_DENIED);
        }

        // 주문 상태 확인 (PENDING 상태만 결제 가능)
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR);
        }

        // 2. 결제 금액 검증
        BigDecimal totalAmount = request.getPaymentAmount().add(request.getPointAmount());
        if (totalAmount.compareTo(order.getTotalAmount()) != 0) {
            throw new BusinessException(ResponseCode.INVALID_AMOUNT);
        }

        // 3. 적립금 잔액 확인 (적립금 사용 시)
        if (request.getPointAmount().compareTo(BigDecimal.ZERO) > 0) {
            var pointBalance = pointTrxMapper.selectPointBalance(memberId);
            if (pointBalance.compareTo(request.getPointAmount()) < 0) {
                throw new BusinessException(ResponseCode.INSUFFICIENT_POINTS);
            }
        }

        // 4. 결제 정보 생성
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setMemberId(memberId);
        payment.setPgType(request.getPgType());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentAmount(request.getPaymentAmount());
        payment.setPointAmount(request.getPointAmount());
        payment.setTotalAmount(totalAmount);
        payment.setStatus("PREPARED");
        payment.setPreparedAt(LocalDateTime.now());

        // 5. PG사 결제 준비 요청
        String pgTransactionId = pgClientManager.prepare(payment);
        payment.setPgTransactionId(pgTransactionId);

        // 6. 결제 정보 저장
        paymentTrxMapper.insertPayment(payment);

        // 7. 결제 이력 기록
        savePaymentHistory(payment.getId(), "PREPARE", "PREPARED", totalAmount, null, null, null);

        log.info("결제 준비 완료: paymentId={}, pgTransactionId={}", payment.getId(), pgTransactionId);

        // 8. 결제 정보 조회 및 반환
        return paymentMapper.selectPaymentById(payment.getId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    @Override
    @Transactional
    public PaymentResponse approvePayment(Long memberId, PaymentApproveRequest request) {
        log.info("결제 승인 시작: memberId={}, paymentId={}", memberId, request.getPaymentId());

        // 1. 결제 정보 조회
        PaymentResponse paymentResponse = paymentMapper.selectPaymentById(request.getPaymentId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 권한 확인
        if (!paymentResponse.getMemberId().equals(memberId)) {
            throw new BusinessException(ResponseCode.ACCESS_DENIED);
        }

        // 결제 상태 확인
        if (!"PREPARED".equals(paymentResponse.getStatus())) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR);
        }

        // 2. Payment Entity 생성
        Payment payment = new Payment();
        payment.setId(paymentResponse.getId());
        payment.setOrderId(paymentResponse.getOrderId());
        payment.setMemberId(paymentResponse.getMemberId());
        payment.setPgType(paymentResponse.getPgType());
        payment.setPaymentMethod(paymentResponse.getPaymentMethod());
        payment.setPaymentAmount(paymentResponse.getPaymentAmount());
        payment.setPointAmount(paymentResponse.getPointAmount());
        payment.setTotalAmount(paymentResponse.getTotalAmount());
        payment.setStatus(paymentResponse.getStatus());
        payment.setPgTransactionId(request.getPgTransactionId());
        payment.setPgApprovalNumber(request.getPgApprovalNumber());

        // 3. PG사 승인 처리
        PgApproveResponse pgResponse = pgClientManager.approve(payment);

        if (!pgResponse.isSuccess()) {
            // 승인 실패 처리
            paymentTrxMapper.updatePaymentError(
                    payment.getId(),
                    pgResponse.getErrorCode(),
                    pgResponse.getErrorMessage(),
                    "FAILED"
            );
            savePaymentHistory(payment.getId(), "APPROVE", "FAILED",
                    payment.getTotalAmount(), null, pgResponse.getErrorCode(), pgResponse.getErrorMessage());
            throw new BusinessException(ResponseCode.PAYMENT_FAILED);
        }

        // 4. 결제 승인 정보 업데이트
        paymentTrxMapper.updatePaymentApproval(
                payment.getId(),
                pgResponse.getTransactionId(),
                pgResponse.getApprovalNumber(),
                "APPROVED"
        );

        // 5. 주문 상태 업데이트 (COMPLETED)
        orderTrxMapper.updateOrderStatus(payment.getOrderId(), "COMPLETED");

        // 6. 적립금 차감 (적립금 사용 시)
        if (payment.getPointAmount().compareTo(BigDecimal.ZERO) > 0) {
            pointTrxMapper.insertPointTransaction(
                    memberId,
                    payment.getPointAmount().negate(),
                    "USE",
                    "결제 사용: 주문번호 " + payment.getOrderId()
            );
        }

        // 7. 적립금 적립 (결제 금액의 1%)
        if (payment.getPaymentAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal earnPoints = payment.getPaymentAmount()
                    .multiply(new BigDecimal("0.01"))
                    .setScale(0, BigDecimal.ROUND_DOWN);
            if (earnPoints.compareTo(BigDecimal.ZERO) > 0) {
                pointTrxMapper.insertPointTransaction(
                        memberId,
                        earnPoints,
                        "EARN",
                        "결제 적립: 주문번호 " + payment.getOrderId()
                );
            }
        }

        // 8. 결제 이력 기록
        savePaymentHistory(payment.getId(), "APPROVE", "APPROVED",
                payment.getTotalAmount(), pgResponse.getTransactionId(), null, null);

        log.info("결제 승인 완료: paymentId={}, approvalNumber={}", payment.getId(), pgResponse.getApprovalNumber());

        // 9. 결제 정보 조회 및 반환
        return paymentMapper.selectPaymentById(payment.getId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    @Override
    @Transactional
    public PaymentResponse cancelPayment(Long memberId, Long paymentId, PaymentCancelRequest request) {
        log.info("결제 취소 시작: memberId={}, paymentId={}", memberId, paymentId);

        // 1. 결제 정보 조회
        PaymentResponse paymentResponse = paymentMapper.selectPaymentById(paymentId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 권한 확인
        if (!paymentResponse.getMemberId().equals(memberId)) {
            throw new BusinessException(ResponseCode.ACCESS_DENIED);
        }

        // 결제 상태 확인 (APPROVED 상태만 취소 가능)
        if (!"APPROVED".equals(paymentResponse.getStatus())) {
            throw new BusinessException(ResponseCode.ORDER_NOT_CANCELABLE);
        }

        // 2. Payment Entity 생성
        Payment payment = new Payment();
        payment.setId(paymentResponse.getId());
        payment.setOrderId(paymentResponse.getOrderId());
        payment.setMemberId(paymentResponse.getMemberId());
        payment.setPgType(paymentResponse.getPgType());
        payment.setPaymentMethod(paymentResponse.getPaymentMethod());
        payment.setPaymentAmount(paymentResponse.getPaymentAmount());
        payment.setPointAmount(paymentResponse.getPointAmount());
        payment.setTotalAmount(paymentResponse.getTotalAmount());
        payment.setStatus(paymentResponse.getStatus());
        payment.setPgTransactionId(paymentResponse.getPgTransactionId());
        payment.setPgApprovalNumber(paymentResponse.getPgApprovalNumber());

        // 3. PG사 취소 처리
        PgCancelResponse pgResponse = pgClientManager.cancel(payment, request.getCancelReason());

        if (!pgResponse.isSuccess()) {
            // 취소 실패 처리
            savePaymentHistory(payment.getId(), "CANCEL", "FAILED",
                    payment.getTotalAmount(), null, pgResponse.getErrorCode(), pgResponse.getErrorMessage());
            throw new BusinessException(ResponseCode.PAYMENT_FAILED);
        }

        // 4. 결제 취소 정보 업데이트
        paymentTrxMapper.updatePaymentCancel(payment.getId(), "CANCELLED");

        // 5. 주문 상태 업데이트 (CANCELLED)
        orderTrxMapper.updateOrderStatus(payment.getOrderId(), "CANCELLED");

        // 6. 적립금 복구 (적립금 사용 시)
        if (payment.getPointAmount().compareTo(BigDecimal.ZERO) > 0) {
            pointTrxMapper.insertPointTransaction(
                    memberId,
                    payment.getPointAmount(),
                    "REFUND",
                    "결제 취소: 주문번호 " + payment.getOrderId()
            );
        }

        // 7. 적립 포인트 차감
        if (payment.getPaymentAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal earnPoints = payment.getPaymentAmount()
                    .multiply(new BigDecimal("0.01"))
                    .setScale(0, BigDecimal.ROUND_DOWN);
            if (earnPoints.compareTo(BigDecimal.ZERO) > 0) {
                pointTrxMapper.insertPointTransaction(
                        memberId,
                        earnPoints.negate(),
                        "CANCEL",
                        "적립금 취소: 주문번호 " + payment.getOrderId()
                );
            }
        }

        // 8. 결제 이력 기록
        savePaymentHistory(payment.getId(), "CANCEL", "CANCELLED",
                payment.getTotalAmount(), pgResponse.getTransactionId(), null, null);

        log.info("결제 취소 완료: paymentId={}", payment.getId());

        // 9. 결제 정보 조회 및 반환
        return paymentMapper.selectPaymentById(payment.getId())
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    @Override
    public PaymentResponse getPayment(Long paymentId) {
        log.info("결제 조회: paymentId={}", paymentId);
        return paymentMapper.selectPaymentById(paymentId)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));
    }

    @Override
    public PaymentListResponse getMyPayments(Long memberId, int page, int size) {
        log.info("내 결제 목록 조회: memberId={}, page={}, size={}", memberId, page, size);

        int offset = page * size;
        List<PaymentResponse> payments = paymentMapper.selectPaymentsByMemberId(memberId, offset, size);
        long totalElements = paymentMapper.countPaymentsByMemberId(memberId);

        return new PaymentListResponse(payments, page, size, totalElements);
    }

    /**
     * 결제 이력 저장
     */
    private void savePaymentHistory(Long paymentId, String action, String status,
                                     BigDecimal amount, String pgResponse,
                                     String errorCode, String errorMessage) {
        PaymentHistory history = new PaymentHistory();
        history.setPaymentId(paymentId);
        history.setAction(action);
        history.setStatus(status);
        history.setAmount(amount);
        history.setPgResponse(pgResponse);
        history.setErrorCode(errorCode);
        history.setErrorMessage(errorMessage);

        paymentHistoryTrxMapper.insertPaymentHistory(history);
    }
}
