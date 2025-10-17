package com.vibepay.repository.order;

import com.vibepay.dto.response.order.OrderResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 주문 조회 Mapper (ReadOnly)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface OrderMapper {

    /**
     * 주문 ID로 주문 조회
     *
     * @param orderId 주문 ID
     * @return 주문 정보
     */
    Optional<OrderResponse> selectOrderById(@Param("orderId") Long orderId);

    /**
     * 회원 ID로 주문 목록 조회 (페이징)
     *
     * @param memberId 회원 ID
     * @param limit 조회 개수
     * @param offset 시작 위치
     * @return 주문 목록
     */
    List<OrderResponse> selectOrdersByMemberId(
            @Param("memberId") Long memberId,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    /**
     * 회원 ID로 주문 총 개수 조회
     *
     * @param memberId 회원 ID
     * @return 주문 총 개수
     */
    int countOrdersByMemberId(@Param("memberId") Long memberId);

    /**
     * 주문번호로 주문 존재 여부 확인
     *
     * @param orderNumber 주문번호
     * @return 존재 여부
     */
    boolean existsByOrderNumber(@Param("orderNumber") String orderNumber);
}
