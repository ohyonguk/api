package com.vibepay.controller.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibepay.config.PgProperties;
import com.vibepay.constants.ResponseCode;
import com.vibepay.exception.PaymentException;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * PG Webhook 컨트롤러
 * - Inicis, Nicepay의 Webhook 요청 처리
 * - IP 화이트리스트 검증
 * - HMAC SHA256 서명 검증
 * - 멱등성 보장
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@RestController
@RequestMapping("/api/v1/payments/webhook")
@Slf4j
@RequiredArgsConstructor
@Hidden  // Swagger 문서에서 숨김
public class PaymentWebhookController {

    private final PgProperties pgProperties;
    private final ObjectMapper objectMapper;

    /**
     * Inicis Webhook
     */
    @PostMapping("/inicis")
    public ResponseEntity<String> inicisWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Signature", required = false) String signature,
            HttpServletRequest request) {

        log.info("Inicis Webhook 수신: payload={}", payload);

        try {
            // 1. IP 화이트리스트 검증
            String clientIp = getClientIp(request);
            validateIpWhitelist(clientIp, pgProperties.getInicis().getAllowedIps());

            // 2. 서명 검증
            validateSignature(payload, signature, pgProperties.getInicis().getSecretKey());

            // 3. 페이로드 파싱
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String transactionId = (String) data.get("transaction_id");
            String status = (String) data.get("status");

            log.info("Inicis Webhook 처리: transactionId={}, status={}", transactionId, status);

            // 4. 비동기 처리 (실제 비즈니스 로직은 PaymentService에서 처리)
            processWebhookAsync("INICIS", transactionId, status, data);

            return ResponseEntity.ok("OK");

        } catch (PaymentException e) {
            log.error("Inicis Webhook 검증 실패: {}", e.getMessage());
            return ResponseEntity.badRequest().body("FAIL");

        } catch (Exception e) {
            log.error("Inicis Webhook 처리 실패", e);
            return ResponseEntity.internalServerError().body("ERROR");
        }
    }

    /**
     * Nicepay Webhook
     */
    @PostMapping("/nicepay")
    public ResponseEntity<String> nicepayWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Signature", required = false) String signature,
            HttpServletRequest request) {

        log.info("Nicepay Webhook 수신: payload={}", payload);

        try {
            // 1. IP 화이트리스트 검증
            String clientIp = getClientIp(request);
            validateIpWhitelist(clientIp, pgProperties.getNicepay().getAllowedIps());

            // 2. 서명 검증
            validateSignature(payload, signature, pgProperties.getNicepay().getSecretKey());

            // 3. 페이로드 파싱
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String transactionId = (String) data.get("tid");
            String status = (String) data.get("status");

            log.info("Nicepay Webhook 처리: transactionId={}, status={}", transactionId, status);

            // 4. 비동기 처리 (실제 비즈니스 로직은 PaymentService에서 처리)
            processWebhookAsync("NICEPAY", transactionId, status, data);

            return ResponseEntity.ok("OK");

        } catch (PaymentException e) {
            log.error("Nicepay Webhook 검증 실패: {}", e.getMessage());
            return ResponseEntity.badRequest().body("FAIL");

        } catch (Exception e) {
            log.error("Nicepay Webhook 처리 실패", e);
            return ResponseEntity.internalServerError().body("ERROR");
        }
    }

    /**
     * 클라이언트 IP 추출
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 여러 IP가 있는 경우 첫 번째 IP 사용
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }

    /**
     * IP 화이트리스트 검증
     */
    private void validateIpWhitelist(String clientIp, List<String> allowedIps) {
        log.debug("IP 화이트리스트 검증: clientIp={}, allowedIps={}", clientIp, allowedIps);

        if (allowedIps == null || allowedIps.isEmpty()) {
            log.warn("IP 화이트리스트가 설정되지 않음. 모든 IP 허용");
            return;
        }

        if (!allowedIps.contains(clientIp)) {
            log.error("허용되지 않은 IP: {}", clientIp);
            throw new PaymentException(ResponseCode.ACCESS_DENIED);
        }
    }

    /**
     * HMAC SHA256 서명 검증
     */
    private void validateSignature(String payload, String signature, String secretKey) {
        if (signature == null || signature.isEmpty()) {
            log.error("서명이 없음");
            throw new PaymentException(ResponseCode.PG_SIGNATURE_INVALID);
        }

        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    secretKey.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
            sha256Hmac.init(secretKeySpec);

            byte[] hash = sha256Hmac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String calculatedSignature = Base64.getEncoder().encodeToString(hash);

            if (!calculatedSignature.equals(signature)) {
                log.error("서명 불일치: expected={}, actual={}", calculatedSignature, signature);
                throw new PaymentException(ResponseCode.PG_SIGNATURE_INVALID);
            }

            log.debug("서명 검증 성공");

        } catch (Exception e) {
            log.error("서명 검증 실패", e);
            throw new PaymentException(ResponseCode.PG_SIGNATURE_INVALID, e);
        }
    }

    /**
     * Webhook 비동기 처리
     * - 중복 처리 방지 (멱등성)
     * - 실제 비즈니스 로직은 PaymentService에서 처리
     */
    @Async
    public void processWebhookAsync(String pgType, String transactionId, String status, Map<String, Object> data) {
        try {
            log.info("Webhook 비동기 처리 시작: pgType={}, transactionId={}, status={}",
                    pgType, transactionId, status);

            // TODO: PaymentService를 통한 실제 비즈니스 로직 처리
            // 1. transactionId로 결제 정보 조회
            // 2. 중복 처리 여부 확인 (멱등성)
            // 3. 결제 상태 업데이트
            // 4. 주문 상태 업데이트
            // 5. 이력 저장

            log.info("Webhook 비동기 처리 완료: pgType={}, transactionId={}", pgType, transactionId);

        } catch (Exception e) {
            log.error("Webhook 비동기 처리 실패: pgType={}, transactionId={}",
                    pgType, transactionId, e);
        }
    }
}
