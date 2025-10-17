package com.vibepay.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * RestTemplate 설정
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Configuration
@Slf4j
public class RestTemplateConfig {

    /**
     * PG 통신용 RestTemplate
     * - Connection Timeout: 5초
     * - Read Timeout: 30초
     * - 로깅 인터셉터 적용
     */
    @Bean("pgRestTemplate")
    public RestTemplate pgRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);  // 5초
        factory.setReadTimeout(30000);    // 30초

        // 응답을 여러 번 읽을 수 있도록 BufferingClientHttpRequestFactory 사용
        BufferingClientHttpRequestFactory bufferingFactory = new BufferingClientHttpRequestFactory(factory);

        RestTemplate restTemplate = new RestTemplate(bufferingFactory);
        restTemplate.setInterceptors(List.of(new LoggingInterceptor()));

        return restTemplate;
    }

    /**
     * RestTemplate 로깅 인터셉터
     */
    @Slf4j
    private static class LoggingInterceptor implements ClientHttpRequestInterceptor {

        @Override
        public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                           ClientHttpRequestExecution execution) throws IOException {
            // 요청 로깅
            if (log.isDebugEnabled()) {
                log.debug("PG Request: {} {}", request.getMethod(), request.getURI());
                log.debug("Request Headers: {}", request.getHeaders());
                if (body.length > 0) {
                    log.debug("Request Body: {}", new String(body, StandardCharsets.UTF_8));
                }
            }

            long startTime = System.currentTimeMillis();
            ClientHttpResponse response = execution.execute(request, body);
            long elapsedTime = System.currentTimeMillis() - startTime;

            // 응답 로깅
            if (log.isDebugEnabled()) {
                log.debug("PG Response: {} ({}ms)", response.getStatusCode(), elapsedTime);
                log.debug("Response Headers: {}", response.getHeaders());
            }

            return response;
        }
    }
}
