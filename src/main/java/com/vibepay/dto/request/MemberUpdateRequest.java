package com.vibepay.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

/**
 * 회원 정보 수정 요청 DTO
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Alias("MemberUpdateRequest")
@Getter
@Setter
@ToString
public class MemberUpdateRequest {

    @Schema(description = "이름", example = "홍길동")
    @Size(max = 50, message = "이름은 최대 50자까지 입력 가능합니다")
    private String name;

    @Schema(description = "이메일", example = "user@example.com")
    @Email(message = "올바른 이메일 형식이 아닙니다")
    private String email;

    @Schema(description = "전화번호", example = "010-1234-5678")
    @Pattern(regexp = "^01[0-9]-\\d{4}-\\d{4}$", message = "전화번호 형식이 올바르지 않습니다 (예: 010-1234-5678)")
    private String phone;

    @Schema(description = "주소", example = "서울특별시 강남구")
    @Size(max = 200, message = "주소는 최대 200자까지 입력 가능합니다")
    private String address;
}
