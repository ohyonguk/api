package com.vibepay.exception;

import com.vibepay.constants.ResponseCode;
import lombok.Getter;

/**
 * 인증 예외
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Getter
public class UnauthorizedException extends RuntimeException {

    private final String code;
    private final String message;

    public UnauthorizedException(ResponseCode responseCode) {
        super(responseCode.getMessage());
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
    }

    public UnauthorizedException(String message) {
        super(message);
        this.code = ResponseCode.UNAUTHORIZED.getCode();
        this.message = message;
    }
}
