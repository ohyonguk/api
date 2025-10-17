package com.vibepay.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API 응답 코드 정의
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Getter
@AllArgsConstructor
public enum ResponseCode {

    // 성공
    SUCCESS("0000", "성공"),

    // 클라이언트 오류 (1xxx)
    INVALID_PARAMETER("1001", "잘못된 파라미터입니다"),
    MISSING_PARAMETER("1002", "필수 파라미터가 누락되었습니다"),
    DATA_NOT_FOUND("1003", "데이터를 찾을 수 없습니다"),
    DUPLICATE_DATA("1004", "중복된 데이터입니다"),
    INVALID_FORMAT("1005", "잘못된 형식입니다"),

    // 인증/인가 오류 (2xxx)
    UNAUTHORIZED("2001", "인증이 필요합니다"),
    INVALID_TOKEN("2002", "유효하지 않은 토큰입니다"),
    EXPIRED_TOKEN("2003", "만료된 토큰입니다"),
    ACCESS_DENIED("2004", "접근 권한이 없습니다"),
    INVALID_CREDENTIALS("2005", "아이디 또는 비밀번호가 일치하지 않습니다"),

    // 비즈니스 로직 오류 (3xxx)
    BUSINESS_ERROR("3000", "비즈니스 처리 중 오류가 발생했습니다"),
    INSUFFICIENT_BALANCE("3001", "잔액이 부족합니다"),
    INVALID_AMOUNT("3002", "유효하지 않은 금액입니다"),
    PAYMENT_FAILED("3003", "결제 처리에 실패했습니다"),
    ORDER_NOT_CANCELABLE("3004", "취소할 수 없는 주문입니다"),
    INSUFFICIENT_POINTS("3005", "적립금이 부족합니다"),

    // PG 연동 오류 (4xxx)
    PG_PREPARE_FAILED("4001", "PG 준비 요청 실패"),
    PG_APPROVE_FAILED("4002", "PG 승인 요청 실패"),
    PG_CANCEL_FAILED("4003", "PG 취소 요청 실패"),
    PG_TIMEOUT("4004", "PG 통신 타임아웃"),
    PG_INVALID_RESPONSE("4005", "잘못된 PG 응답 형식"),
    PG_DUPLICATE_APPROVE("4006", "중복 승인 요청"),
    PG_PAYMENT_NOT_FOUND("4007", "결제 정보 없음"),
    PG_STATUS_MISMATCH("4008", "결제 상태 불일치"),
    PG_SIGNATURE_INVALID("4009", "Webhook 서명 검증 실패"),

    // 서버 오류 (9xxx)
    INTERNAL_SERVER_ERROR("9000", "서버 내부 오류가 발생했습니다"),
    DATABASE_ERROR("9001", "데이터베이스 오류가 발생했습니다"),
    EXTERNAL_API_ERROR("9002", "외부 API 호출 중 오류가 발생했습니다");

    private final String code;
    private final String message;
}
