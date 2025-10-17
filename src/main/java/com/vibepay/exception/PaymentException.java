package com.vibepay.exception;

import com.vibepay.constants.ResponseCode;
import lombok.Getter;

/**
 * 결제 처리 예외
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Getter
public class PaymentException extends RuntimeException {

    private final String code;
    private final String message;

    public PaymentException(ResponseCode responseCode) {
        super(responseCode.getMessage());
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
    }

    public PaymentException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public PaymentException(ResponseCode responseCode, Throwable cause) {
        super(responseCode.getMessage(), cause);
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
    }
}
