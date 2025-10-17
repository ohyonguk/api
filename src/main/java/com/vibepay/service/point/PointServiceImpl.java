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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 적립금 서비스 구현 클래스
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {

    private final PointMapper pointMapper;
    private final PointTrxMapper pointTrxMapper;

    /**
     * 잔액 조회
     * - 현재 잔액, 총 적립 금액, 총 사용 금액 조회
     */
    @Override
    @Transactional(readOnly = true)
    public PointBalanceResponse getBalance(Long memberId) {
        log.debug("적립금 잔액 조회: memberId={}", memberId);

        BigDecimal balance = pointMapper.findCurrentBalance(memberId);
        BigDecimal totalEarned = pointMapper.getTotalEarned(memberId);
        BigDecimal totalUsed = pointMapper.getTotalUsed(memberId);

        PointBalanceResponse response = new PointBalanceResponse();
        response.setBalance(balance != null ? balance : BigDecimal.ZERO);
        response.setTotalEarned(totalEarned != null ? totalEarned : BigDecimal.ZERO);
        response.setTotalUsed(totalUsed != null ? totalUsed : BigDecimal.ZERO);

        return response;
    }

    /**
     * 적립금 충전
     * - 현재 잔액 조회 (FOR UPDATE로 동시성 제어)
     * - 새로운 거래 생성 (type: CHARGE)
     * - balance = 현재 잔액 + 충전 금액
     */
    @Override
    @Transactional
    public void charge(Long memberId, PointChargeRequest request) {
        log.info("적립금 충전 시작: memberId={}, amount={}", memberId, request.getAmount());

        // 금액 검증
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResponseCode.INVALID_AMOUNT);
        }

        // 현재 잔액 조회 (FOR UPDATE)
        BigDecimal currentBalance = pointMapper.findCurrentBalanceForUpdate(memberId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        // 새로운 잔액 계산
        BigDecimal newBalance = currentBalance.add(request.getAmount());

        // 적립금 거래 생성
        Point point = new Point();
        point.setMemberId(memberId);
        point.setType("CHARGE");
        point.setAmount(request.getAmount());
        point.setBalance(newBalance);
        point.setDescription(request.getDescription() != null ? request.getDescription() : "적립금 충전");
        point.setCreatedAt(LocalDateTime.now());

        // DB 저장
        int insertedRows = pointTrxMapper.insert(point);
        if (insertedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("적립금 충전 완료: memberId={}, amount={}, newBalance={}", memberId, request.getAmount(), newBalance);
    }

    /**
     * 거래 내역 조회
     * - 페이징 처리된 거래 내역 조회
     */
    @Override
    @Transactional(readOnly = true)
    public PointTransactionListResponse getTransactions(Long memberId, int page, int size) {
        log.debug("적립금 거래 내역 조회: memberId={}, page={}, size={}", memberId, page, size);

        // 페이징 계산
        int offset = page * size;

        // 거래 내역 조회
        List<PointTransactionResponse> transactions = pointMapper.findTransactionsByMemberId(memberId, offset, size);
        int totalCount = pointMapper.countTransactionsByMemberId(memberId);

        PointTransactionListResponse response = new PointTransactionListResponse();
        response.setTransactions(transactions);
        response.setTotalCount(totalCount);

        return response;
    }

    /**
     * 적립금 환불
     * - 현재 잔액 조회 (FOR UPDATE로 동시성 제어)
     * - 새로운 거래 생성 (type: REFUND)
     * - balance = 현재 잔액 + 환불 금액
     */
    @Override
    @Transactional
    public void refund(Long memberId, PointRefundRequest request) {
        log.info("적립금 환불 시작: memberId={}, paymentId={}, amount={}",
                memberId, request.getPaymentId(), request.getAmount());

        // 금액 검증
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResponseCode.INVALID_AMOUNT);
        }

        // 현재 잔액 조회 (FOR UPDATE)
        BigDecimal currentBalance = pointMapper.findCurrentBalanceForUpdate(memberId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        // 새로운 잔액 계산
        BigDecimal newBalance = currentBalance.add(request.getAmount());

        // 적립금 거래 생성
        Point point = new Point();
        point.setMemberId(memberId);
        point.setType("REFUND");
        point.setAmount(request.getAmount());
        point.setBalance(newBalance);
        point.setDescription(request.getReason());
        point.setPaymentId(request.getPaymentId());
        point.setCreatedAt(LocalDateTime.now());

        // DB 저장
        int insertedRows = pointTrxMapper.insert(point);
        if (insertedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("적립금 환불 완료: memberId={}, amount={}, newBalance={}", memberId, request.getAmount(), newBalance);
    }

    /**
     * 적립금 사용 (내부 메서드, 결제 시 호출)
     * - 현재 잔액 조회 (FOR UPDATE로 동시성 제어)
     * - 잔액 검증
     * - 새로운 거래 생성 (type: USE)
     * - amount는 음수로 저장
     * - balance = 현재 잔액 - 사용 금액
     */
    @Override
    @Transactional
    public void use(Long memberId, Long paymentId, BigDecimal amount, String description) {
        log.info("적립금 사용 시작: memberId={}, paymentId={}, amount={}", memberId, paymentId, amount);

        // 금액 검증
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResponseCode.INVALID_AMOUNT);
        }

        // 현재 잔액 조회 (FOR UPDATE)
        BigDecimal currentBalance = pointMapper.findCurrentBalanceForUpdate(memberId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        // 잔액 검증
        if (currentBalance.compareTo(amount) < 0) {
            log.warn("적립금 잔액 부족: memberId={}, currentBalance={}, requestAmount={}",
                    memberId, currentBalance, amount);
            throw new BusinessException(ResponseCode.INSUFFICIENT_POINTS);
        }

        // 새로운 잔액 계산
        BigDecimal newBalance = currentBalance.subtract(amount);

        // 적립금 거래 생성 (amount는 음수로 저장)
        Point point = new Point();
        point.setMemberId(memberId);
        point.setType("USE");
        point.setAmount(amount.negate());  // 음수로 저장
        point.setBalance(newBalance);
        point.setDescription(description != null ? description : "적립금 사용");
        point.setPaymentId(paymentId);
        point.setCreatedAt(LocalDateTime.now());

        // DB 저장
        int insertedRows = pointTrxMapper.insert(point);
        if (insertedRows == 0) {
            throw new BusinessException(ResponseCode.DATABASE_ERROR);
        }

        log.info("적립금 사용 완료: memberId={}, amount={}, newBalance={}", memberId, amount, newBalance);
    }
}
