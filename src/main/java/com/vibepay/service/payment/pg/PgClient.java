package com.vibepay.service.payment.pg;

import com.vibepay.service.payment.pg.dto.PgApproveRequest;
import com.vibepay.service.payment.pg.dto.PgApproveResponse;
import com.vibepay.service.payment.pg.dto.PgCancelRequest;
import com.vibepay.service.payment.pg.dto.PgCancelResponse;
import com.vibepay.service.payment.pg.dto.PgPrepareRequest;
import com.vibepay.service.payment.pg.dto.PgPrepareResponse;

/**
 * PG 클라이언트 인터페이스
 * - 모든 PG사는 이 인터페이스를 구현해야 함
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
public interface PgClient {

    /**
     * PG 타입 반환
     *
     * @return PG 타입 (INICIS, NICEPAY)
     */
    String getPgType();

    /**
     * 결제 준비
     *
     * @param request 결제 준비 요청
     * @return 결제 준비 응답
     */
    PgPrepareResponse prepare(PgPrepareRequest request);

    /**
     * 결제 승인
     *
     * @param request 결제 승인 요청
     * @return 결제 승인 응답
     */
    PgApproveResponse approve(PgApproveRequest request);

    /**
     * 결제 취소
     *
     * @param request 결제 취소 요청
     * @return 결제 취소 응답
     */
    PgCancelResponse cancel(PgCancelRequest request);
}
