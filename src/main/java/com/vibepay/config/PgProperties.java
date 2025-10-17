package com.vibepay.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * PG사 설정 프로퍼티
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-17
 */
@Configuration
@ConfigurationProperties(prefix = "pg")
@Getter
@Setter
public class PgProperties {

    private InicisProperties inicis;
    private NicepayProperties nicepay;

    @Getter
    @Setter
    public static class InicisProperties {
        private String apiUrl;
        private String merchantId;
        private String apiKey;
        private String secretKey;
        private List<String> allowedIps;
        private TimeoutProperties timeout;
    }

    @Getter
    @Setter
    public static class NicepayProperties {
        private String apiUrl;
        private String clientId;
        private String secretKey;
        private List<String> allowedIps;
        private TimeoutProperties timeout;
    }

    @Getter
    @Setter
    public static class TimeoutProperties {
        private int connect;
        private int read;
    }
}
