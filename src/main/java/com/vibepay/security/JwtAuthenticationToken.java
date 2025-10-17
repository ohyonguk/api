package com.vibepay.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * JWT 인증 토큰
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
public class JwtAuthenticationToken extends AbstractAuthenticationToken {

    private final UserPrincipal principal;
    private final String credentials;

    public JwtAuthenticationToken(
            UserPrincipal principal,
            String credentials,
            Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.credentials = credentials;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return credentials;
    }

    @Override
    public UserPrincipal getPrincipal() {
        return principal;
    }
}
