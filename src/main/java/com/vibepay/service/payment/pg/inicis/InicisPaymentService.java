package com.vibepay.service.payment.pg.inicis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibepay.config.PgProperties;
import com.vibepay.constants.ResponseCode;
import com.vibepay.entity.InterfaceLog;
import com.vibepay.exception.PaymentException;
import com.vibepay.repository.log.InterfaceLogMapper;
import com.vibepay.service.payment.pg.PgClient;
import com.vibepay.service.payment.pg.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Inicis PG 클라이언트 구현체
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Service("inicisPaymentService")
@Slf4j
@RequiredArgsConstructor
public class InicisPaymentService implements PgClient {

    private static final String PG_TYPE = "INICIS";

    private final RestTemplate pgRestTemplate;
    private final PgProperties pgProperties;
    private final InterfaceLogMapper interfaceLogMapper;
    private final ObjectMapper objectMapper;

    @Override
    public String getPgType() {
        return PG_TYPE;
    }

    @Override
    public PgPrepareResponse prepare(PgPrepareRequest request) {
        log.info("Inicis 결제 준비 시작: orderId={}, amount={}", request.getOrderId(), request.getAmount());

        String url = pgProperties.getInicis().getApiUrl() + "/api/v1/payments/prepare";
        String interfaceType = "PAYMENT_PREPARE";

        try {
            // 요청 데이터 구성
            Map<String, Object> requestBody = buildPrepareRequest(request);
            HttpHeaders headers = buildHeaders();

            long startTime = System.currentTimeMillis();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // PG 호출
            ResponseEntity<Map> response = pgRestTemplate.exchange(
                    url, HttpMethod.POST, entity, Map.class
            );

            long elapsedTime = System.currentTimeMillis() - startTime;

            // 인터페이스 로그 저장
            saveInterfaceLog(interfaceType, url, HttpMethod.POST.name(), headers,
                    requestBody, response.getStatusCodeValue(), response.getHeaders(),
                    response.getBody(), elapsedTime, null);

            // 응답 파싱
            return parsePrepareResponse(response.getBody());

        } catch (HttpStatusCodeException e) {
            log.error("Inicis 결제 준비 HTTP 오류: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, e.getStatusCode().value(), e.getMessage());
            throw new PaymentException(ResponseCode.PG_PREPARE_FAILED, e);

        } catch (ResourceAccessException e) {
            log.error("Inicis 결제 준비 타임아웃: url={}", url, e);
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, 0, "Timeout");
            throw new PaymentException(ResponseCode.PG_TIMEOUT, e);

        } catch (Exception e) {
            log.error("Inicis 결제 준비 실패: orderId={}", request.getOrderId(), e);
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, 0, e.getMessage());
            throw new PaymentException(ResponseCode.PG_PREPARE_FAILED, e);
        }
    }

    @Override
    public PgApproveResponse approve(PgApproveRequest request) {
        log.info("Inicis 결제 승인 시작: transactionId={}, amount={}", request.getTransactionId(), request.getAmount());

        String url = pgProperties.getInicis().getApiUrl() + "/api/v1/payments/approve";
        String interfaceType = "PAYMENT_APPROVE";

        try {
            // 요청 데이터 구성
            Map<String, Object> requestBody = buildApproveRequest(request);
            HttpHeaders headers = buildHeaders();

            long startTime = System.currentTimeMillis();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // PG 호출
            ResponseEntity<Map> response = pgRestTemplate.exchange(
                    url, HttpMethod.POST, entity, Map.class
            );

            long elapsedTime = System.currentTimeMillis() - startTime;

            // 인터페이스 로그 저장
            saveInterfaceLog(interfaceType, url, HttpMethod.POST.name(), headers,
                    requestBody, response.getStatusCodeValue(), response.getHeaders(),
                    response.getBody(), elapsedTime, null);

            // 응답 파싱
            return parseApproveResponse(response.getBody());

        } catch (HttpStatusCodeException e) {
            log.error("Inicis 결제 승인 HTTP 오류: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, e.getStatusCode().value(), e.getMessage());
            throw new PaymentException(ResponseCode.PG_APPROVE_FAILED, e);

        } catch (ResourceAccessException e) {
            log.error("Inicis 결제 승인 타임아웃: url={}", url, e);
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, 0, "Timeout");
            throw new PaymentException(ResponseCode.PG_TIMEOUT, e);

        } catch (Exception e) {
            log.error("Inicis 결제 승인 실패: transactionId={}", request.getTransactionId(), e);
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, 0, e.getMessage());
            throw new PaymentException(ResponseCode.PG_APPROVE_FAILED, e);
        }
    }

    @Override
    public PgCancelResponse cancel(PgCancelRequest request) {
        log.info("Inicis 결제 취소 시작: transactionId={}, amount={}", request.getTransactionId(), request.getCancelAmount());

        String url = pgProperties.getInicis().getApiUrl() + "/api/v1/payments/cancel";
        String interfaceType = "PAYMENT_CANCEL";

        try {
            // 요청 데이터 구성
            Map<String, Object> requestBody = buildCancelRequest(request);
            HttpHeaders headers = buildHeaders();

            long startTime = System.currentTimeMillis();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // PG 호출
            ResponseEntity<Map> response = pgRestTemplate.exchange(
                    url, HttpMethod.POST, entity, Map.class
            );

            long elapsedTime = System.currentTimeMillis() - startTime;

            // 인터페이스 로그 저장
            saveInterfaceLog(interfaceType, url, HttpMethod.POST.name(), headers,
                    requestBody, response.getStatusCodeValue(), response.getHeaders(),
                    response.getBody(), elapsedTime, null);

            // 응답 파싱
            return parseCancelResponse(response.getBody());

        } catch (HttpStatusCodeException e) {
            log.error("Inicis 결제 취소 HTTP 오류: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, e.getStatusCode().value(), e.getMessage());
            throw new PaymentException(ResponseCode.PG_CANCEL_FAILED, e);

        } catch (ResourceAccessException e) {
            log.error("Inicis 결제 취소 타임아웃: url={}", url, e);
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, 0, "Timeout");
            throw new PaymentException(ResponseCode.PG_TIMEOUT, e);

        } catch (Exception e) {
            log.error("Inicis 결제 취소 실패: transactionId={}", request.getTransactionId(), e);
            saveErrorLog(interfaceType, url, HttpMethod.POST.name(), request, 0, e.getMessage());
            throw new PaymentException(ResponseCode.PG_CANCEL_FAILED, e);
        }
    }

    /**
     * Inicis 준비 요청 데이터 구성
     */
    private Map<String, Object> buildPrepareRequest(PgPrepareRequest request) {
        Map<String, Object> data = new HashMap<>();
        data.put("merchant_id", pgProperties.getInicis().getMerchantId());
        data.put("order_id", request.getOrderId());
        data.put("order_name", request.getOrderName());
        data.put("amount", request.getAmount());
        data.put("payment_method", request.getPaymentMethod());
        data.put("customer_name", request.getCustomerName());
        data.put("customer_email", request.getCustomerEmail());
        data.put("customer_phone", request.getCustomerPhone());
        data.put("return_url", request.getReturnUrl());
        return data;
    }

    /**
     * Inicis 승인 요청 데이터 구성
     */
    private Map<String, Object> buildApproveRequest(PgApproveRequest request) {
        Map<String, Object> data = new HashMap<>();
        data.put("merchant_id", pgProperties.getInicis().getMerchantId());
        data.put("transaction_id", request.getTransactionId());
        data.put("order_id", request.getOrderId());
        data.put("amount", request.getAmount());
        return data;
    }

    /**
     * Inicis 취소 요청 데이터 구성
     */
    private Map<String, Object> buildCancelRequest(PgCancelRequest request) {
        Map<String, Object> data = new HashMap<>();
        data.put("merchant_id", pgProperties.getInicis().getMerchantId());
        data.put("transaction_id", request.getTransactionId());
        data.put("order_id", request.getOrderId());
        data.put("cancel_amount", request.getCancelAmount());
        data.put("cancel_reason", request.getCancelReason());
        return data;
    }

    /**
     * HTTP 헤더 구성
     */
    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + pgProperties.getInicis().getApiKey());
        headers.set("X-Merchant-Id", pgProperties.getInicis().getMerchantId());
        return headers;
    }

    /**
     * 준비 응답 파싱
     */
    private PgPrepareResponse parsePrepareResponse(Map<String, Object> responseBody) {
        String resultCode = (String) responseBody.get("result_code");
        boolean success = "0000".equals(resultCode);

        return PgPrepareResponse.builder()
                .success(success)
                .transactionId((String) responseBody.get("transaction_id"))
                .errorCode(success ? null : resultCode)
                .errorMessage(success ? null : (String) responseBody.get("result_message"))
                .build();
    }

    /**
     * 승인 응답 파싱
     */
    private PgApproveResponse parseApproveResponse(Map<String, Object> responseBody) {
        String resultCode = (String) responseBody.get("result_code");
        boolean success = "0000".equals(resultCode);

        return PgApproveResponse.builder()
                .success(success)
                .transactionId((String) responseBody.get("transaction_id"))
                .approvalNumber(success ? (String) responseBody.get("approval_number") : null)
                .approvedAmount(success ? objectMapper.convertValue(responseBody.get("approved_amount"), java.math.BigDecimal.class) : null)
                .approvedAt(success ? LocalDateTime.now() : null)
                .errorCode(success ? null : resultCode)
                .errorMessage(success ? null : (String) responseBody.get("result_message"))
                .build();
    }

    /**
     * 취소 응답 파싱
     */
    private PgCancelResponse parseCancelResponse(Map<String, Object> responseBody) {
        String resultCode = (String) responseBody.get("result_code");
        boolean success = "0000".equals(resultCode);

        return PgCancelResponse.builder()
                .success(success)
                .transactionId((String) responseBody.get("transaction_id"))
                .cancelNumber(success ? (String) responseBody.get("cancel_number") : null)
                .canceledAmount(success ? objectMapper.convertValue(responseBody.get("canceled_amount"), java.math.BigDecimal.class) : null)
                .canceledAt(success ? LocalDateTime.now() : null)
                .errorCode(success ? null : resultCode)
                .errorMessage(success ? null : (String) responseBody.get("result_message"))
                .build();
    }

    /**
     * 인터페이스 로그 저장
     */
    private void saveInterfaceLog(String interfaceType, String url, String method,
                                 HttpHeaders requestHeaders, Object requestBody,
                                 int responseStatus, HttpHeaders responseHeaders,
                                 Object responseBody, long elapsedTime, String errorMessage) {
        try {
            InterfaceLog log = InterfaceLog.builder()
                    .interfaceType(interfaceType)
                    .pgType(PG_TYPE)
                    .requestUrl(url)
                    .requestMethod(method)
                    .requestHeaders(toJson(requestHeaders))
                    .requestBody(toJson(requestBody))
                    .responseStatus(responseStatus)
                    .responseHeaders(toJson(responseHeaders))
                    .responseBody(toJson(responseBody))
                    .elapsedTime(elapsedTime)
                    .errorMessage(errorMessage)
                    .build();

            interfaceLogMapper.insert(log);
        } catch (Exception e) {
            log.error("인터페이스 로그 저장 실패", e);
        }
    }

    /**
     * 에러 로그 저장
     */
    private void saveErrorLog(String interfaceType, String url, String method,
                             Object requestBody, int statusCode, String errorMessage) {
        try {
            InterfaceLog log = InterfaceLog.builder()
                    .interfaceType(interfaceType)
                    .pgType(PG_TYPE)
                    .requestUrl(url)
                    .requestMethod(method)
                    .requestBody(toJson(requestBody))
                    .responseStatus(statusCode)
                    .errorMessage(errorMessage)
                    .build();

            interfaceLogMapper.insert(log);
        } catch (Exception e) {
            log.error("에러 로그 저장 실패", e);
        }
    }

    /**
     * 객체를 JSON 문자열로 변환
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj != null ? obj.toString() : null;
        }
    }
}
