package com.vibepay.repository.log;

import com.vibepay.entity.InterfaceLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 외부 인터페이스 로그 Mapper
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Mapper
public interface InterfaceLogMapper {

    /**
     * 인터페이스 로그 저장
     *
     * @param log 인터페이스 로그
     * @return 저장된 행 수
     */
    int insert(InterfaceLog log);

    /**
     * 인터페이스 로그 조회
     *
     * @param id 로그 ID
     * @return 인터페이스 로그
     */
    InterfaceLog selectById(Long id);
}
