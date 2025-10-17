package com.vibepay.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

/**
 * 로그인 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Alias("MemberLoginRequest")
@Getter
@Setter
@ToString(exclude = "password")
public class MemberLoginRequest {

    @Schema(description = "로그인 ID", example = "user123", required = true)
    @NotBlank(message = "로그인 ID는 필수입니다")
    private String loginId;

    @Schema(description = "비밀번호", example = "password123!", required = true)
    @NotBlank(message = "비밀번호는 필수입니다")
    private String password;
}
