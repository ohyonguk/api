package com.vibepay.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

/**
 * 로그인 응답 DTO (JWT 토큰 포함)
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Alias("MemberLoginResponse")
@Getter
@Setter
@ToString
@AllArgsConstructor
public class MemberLoginResponse {

    @Schema(description = "JWT 액세스 토큰")
    private String accessToken;

    @Schema(description = "토큰 타입 (Bearer)")
    private String tokenType;

    @Schema(description = "회원 정보")
    private MemberResponse member;

    public static MemberLoginResponse of(String accessToken, MemberResponse member) {
        return new MemberLoginResponse(accessToken, "Bearer", member);
    }
}
