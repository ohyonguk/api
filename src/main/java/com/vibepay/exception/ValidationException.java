package com.vibepay.exception;

import com.vibepay.constants.ResponseCode;
import lombok.Getter;

/**
 * 유효성 검사 예외
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Getter
public class ValidationException extends RuntimeException {

    private final String code;
    private final String message;

    public ValidationException(ResponseCode responseCode) {
        super(responseCode.getMessage());
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
    }

    public ValidationException(String message) {
        super(message);
        this.code = ResponseCode.INVALID_PARAMETER.getCode();
        this.message = message;
    }
}
