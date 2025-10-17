package com.vibepay.controller;

import com.vibepay.dto.request.MemberLoginRequest;
import com.vibepay.dto.request.MemberSignupRequest;
import com.vibepay.dto.request.MemberUpdateRequest;
import com.vibepay.dto.response.ApiResponse;
import com.vibepay.dto.response.MemberLoginResponse;
import com.vibepay.dto.response.MemberResponse;
import com.vibepay.security.UserPrincipal;
import com.vibepay.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 회원 관리 컨트롤러
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@RestController
@RequestMapping("/members")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "회원 관리", description = "회원 가입, 로그인, 내 정보 조회/수정/삭제 API")
public class MemberController {

    private final MemberService memberService;

    /**
     * 회원가입
     */
    @Operation(summary = "회원가입", description = "신규 회원을 등록합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "회원가입 성공",
                    content = @Content(schema = @Schema(implementation = MemberResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (중복 ID/이메일, 유효성 검사 실패)"
            )
    })
    @PostMapping("/signup")
    public ApiResponse<MemberResponse> signup(
            @RequestBody @Valid MemberSignupRequest request) {
        log.info("회원가입 요청: loginId={}", request.getLoginId());
        MemberResponse response = memberService.signup(request);
        return ApiResponse.success(response);
    }

    /**
     * 로그인
     */
    @Operation(summary = "로그인", description = "로그인 후 JWT 토큰을 발급받습니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "로그인 성공",
                    content = @Content(schema = @Schema(implementation = MemberLoginResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패 (아이디 또는 비밀번호 불일치)"
            )
    })
    @PostMapping("/login")
    public ApiResponse<MemberLoginResponse> login(
            @RequestBody @Valid MemberLoginRequest request) {
        log.info("로그인 요청: loginId={}", request.getLoginId());
        MemberLoginResponse response = memberService.login(request);
        return ApiResponse.success(response);
    }

    /**
     * 로그아웃
     */
    @Operation(summary = "로그아웃", description = "로그아웃 처리 (현재는 클라이언트에서 토큰 삭제)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "로그아웃 성공"
            )
    })
    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        log.info("로그아웃 요청: memberId={}", principal.getMemberId());
        // 현재는 클라이언트에서 토큰을 삭제하는 방식으로 로그아웃 처리
        // 필요 시 Redis를 활용한 토큰 블랙리스트 구현 가능
        return ApiResponse.success();
    }

    /**
     * 내 정보 조회
     */
    @Operation(summary = "내 정보 조회", description = "인증된 사용자의 정보를 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = MemberResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/me")
    public ApiResponse<MemberResponse> getMe(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        log.info("내 정보 조회 요청: memberId={}", principal.getMemberId());
        MemberResponse response = memberService.getMe(principal.getMemberId());
        return ApiResponse.success(response);
    }

    /**
     * 내 정보 수정
     */
    @Operation(summary = "내 정보 수정", description = "인증된 사용자의 정보를 수정합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "수정 성공",
                    content = @Content(schema = @Schema(implementation = MemberResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (유효성 검사 실패)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PutMapping("/me")
    public ApiResponse<MemberResponse> updateMe(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody @Valid MemberUpdateRequest request) {
        log.info("내 정보 수정 요청: memberId={}", principal.getMemberId());
        MemberResponse response = memberService.updateMe(principal.getMemberId(), request);
        return ApiResponse.success(response);
    }

    /**
     * 회원 탈퇴
     */
    @Operation(summary = "회원 탈퇴", description = "인증된 사용자의 계정을 삭제합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "탈퇴 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @DeleteMapping("/me")
    public ApiResponse<Void> deleteMe(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        log.info("회원 탈퇴 요청: memberId={}", principal.getMemberId());
        memberService.deleteMe(principal.getMemberId());
        return ApiResponse.success();
    }
}
