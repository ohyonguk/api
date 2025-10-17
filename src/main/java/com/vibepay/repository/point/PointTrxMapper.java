package com.vibepay.repository.point;

import com.vibepay.entity.Point;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 적립금 등록/수정/삭제 Mapper (Read/Write)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface PointTrxMapper {

    /**
     * 적립금 거래 저장
     *
     * @param point 적립금 거래 정보
     * @return 저장된 행 수
     */
    int insert(Point point);

    /**
     * 적립금 거래 저장 (간편 메서드)
     *
     * @param memberId 회원 ID
     * @param amount 금액
     * @param type 거래 유형 (CHARGE, USE, REFUND, EARN, CANCEL)
     * @param description 설명
     * @return 저장된 행 수
     */
    int insertPointTransaction(
            @Param("memberId") Long memberId,
            @Param("amount") BigDecimal amount,
            @Param("type") String type,
            @Param("description") String description);

    /**
     * 회원 적립금 잔액 조회
     *
     * @param memberId 회원 ID
     * @return 적립금 잔액
     */
    BigDecimal selectPointBalance(@Param("memberId") Long memberId);
}
