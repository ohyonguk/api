package com.vibepay.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vibepay.constants.ResponseCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 공통 API 응답 형식
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private LocalDateTime timestamp;
    private String code;
    private String message;
    private T payload;

    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ApiResponse(T payload) {
        this();
        this.code = ResponseCode.SUCCESS.getCode();
        this.message = ResponseCode.SUCCESS.getMessage();
        this.payload = payload;
    }

    public ApiResponse(ResponseCode responseCode) {
        this();
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
    }

    public ApiResponse(ResponseCode responseCode, T payload) {
        this();
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
        this.payload = payload;
    }

    public ApiResponse(String code, String message) {
        this();
        this.code = code;
        this.message = message;
    }

    public ApiResponse(String code, String message, T payload) {
        this();
        this.code = code;
        this.message = message;
        this.payload = payload;
    }

    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(ResponseCode.SUCCESS);
    }

    public static <T> ApiResponse<T> success(T payload) {
        return new ApiResponse<>(payload);
    }

    public static <T> ApiResponse<T> error(ResponseCode responseCode) {
        return new ApiResponse<>(responseCode);
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(code, message);
    }
}
