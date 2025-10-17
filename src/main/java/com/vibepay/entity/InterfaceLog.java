package com.vibepay.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.time.LocalDateTime;

/**
 * 외부 인터페이스 로그 Entity
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Alias("InterfaceLog")
@Getter
@Setter
@ToString
@Builder
public class InterfaceLog {

    private Long id;
    private String interfaceType;  // PAYMENT_PREPARE, PAYMENT_APPROVE, PAYMENT_CANCEL
    private String pgType;  // INICIS, NICEPAY
    private String requestUrl;
    private String requestMethod;
    private String requestHeaders;
    private String requestBody;
    private Integer responseStatus;
    private String responseHeaders;
    private String responseBody;
    private Long elapsedTime;  // milliseconds
    private String errorMessage;
    private LocalDateTime createdAt;
}
