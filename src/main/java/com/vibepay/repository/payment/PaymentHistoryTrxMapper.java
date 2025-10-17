package com.vibepay.repository.payment;

import com.vibepay.entity.PaymentHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 결제 이력 등록 Mapper (Read/Write)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface PaymentHistoryTrxMapper {

    /**
     * 결제 이력 등록
     *
     * @param history 결제 이력
     * @return 등록된 행 수
     */
    int insertPaymentHistory(PaymentHistory history);
}
