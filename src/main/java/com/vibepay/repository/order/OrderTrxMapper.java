package com.vibepay.repository.order;

import com.vibepay.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 주문 CUD Mapper (Read/Write)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-16
 */
@Mapper
public interface OrderTrxMapper {

    /**
     * 주문 생성
     *
     * @param order 주문 정보
     * @return 생성된 레코드 수
     */
    int insertOrder(Order order);

    /**
     * 주문 상태 변경
     *
     * @param orderId 주문 ID
     * @param status 변경할 상태
     * @return 수정된 레코드 수
     */
    int updateOrderStatus(
            @Param("orderId") Long orderId,
            @Param("status") String status
    );
}
