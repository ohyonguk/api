package com.vibepay.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * 인증된 사용자 정보
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Getter
@AllArgsConstructor
@ToString
public class UserPrincipal {

    private Long memberId;
    private String loginId;
    private String email;
}
