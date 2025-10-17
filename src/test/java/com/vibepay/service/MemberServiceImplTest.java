package com.vibepay.service;

import com.vibepay.constants.ResponseCode;
import com.vibepay.dto.request.MemberLoginRequest;
import com.vibepay.dto.request.MemberSignupRequest;
import com.vibepay.dto.request.MemberUpdateRequest;
import com.vibepay.dto.response.MemberLoginResponse;
import com.vibepay.dto.response.MemberResponse;
import com.vibepay.entity.Member;
import com.vibepay.exception.BusinessException;
import com.vibepay.exception.UnauthorizedException;
import com.vibepay.repository.MemberMapper;
import com.vibepay.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * MemberService 테스트
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MemberService 테스트")
class MemberServiceImplTest {

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private MemberServiceImpl memberService;

    private MemberSignupRequest signupRequest;
    private MemberLoginRequest loginRequest;
    private MemberUpdateRequest updateRequest;
    private Member member;
    private MemberResponse memberResponse;

    @BeforeEach
    void setUp() {
        // Given: 테스트 데이터 준비
        signupRequest = new MemberSignupRequest();
        signupRequest.setLoginId("testuser");
        signupRequest.setPassword("password123!");
        signupRequest.setName("테스트유저");
        signupRequest.setEmail("test@example.com");
        signupRequest.setPhone("010-1234-5678");
        signupRequest.setAddress("서울특별시 강남구");

        loginRequest = new MemberLoginRequest();
        loginRequest.setLoginId("testuser");
        loginRequest.setPassword("password123!");

        updateRequest = new MemberUpdateRequest();
        updateRequest.setName("수정된이름");
        updateRequest.setEmail("updated@example.com");
        updateRequest.setPhone("010-9999-9999");

        member = new Member();
        member.setId(1L);
        member.setLoginId("testuser");
        member.setPassword("encodedPassword");
        member.setName("테스트유저");
        member.setEmail("test@example.com");
        member.setPhone("010-1234-5678");
        member.setAddress("서울특별시 강남구");

        memberResponse = new MemberResponse();
        memberResponse.setId(1L);
        memberResponse.setLoginId("testuser");
        memberResponse.setName("테스트유저");
        memberResponse.setEmail("test@example.com");
        memberResponse.setPhone("010-1234-5678");
        memberResponse.setAddress("서울특별시 강남구");
    }

    @Test
    @DisplayName("회원가입 성공")
    void signup_Success() {
        // Given
        given(memberMapper.selectByLoginId(anyString())).willReturn(Optional.empty());
        given(memberMapper.selectByEmail(anyString())).willReturn(Optional.empty());
        given(passwordEncoder.encode(anyString())).willReturn("encodedPassword");
        given(memberMapper.insert(any(Member.class))).willReturn(1);
        given(memberMapper.selectResponseById(anyLong())).willReturn(Optional.of(memberResponse));

        // When
        MemberResponse result = memberService.signup(signupRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getLoginId()).isEqualTo(signupRequest.getLoginId());
        assertThat(result.getEmail()).isEqualTo(signupRequest.getEmail());

        then(memberMapper).should().selectByLoginId(signupRequest.getLoginId());
        then(memberMapper).should().selectByEmail(signupRequest.getEmail());
        then(passwordEncoder).should().encode(signupRequest.getPassword());
        then(memberMapper).should().insert(any(Member.class));
        then(memberMapper).should().selectResponseById(anyLong());
    }

    @Test
    @DisplayName("회원가입 실패 - 중복 로그인 ID")
    void signup_Fail_DuplicateLoginId() {
        // Given
        given(memberMapper.selectByLoginId(anyString())).willReturn(Optional.of(member));

        // When & Then
        assertThatThrownBy(() -> memberService.signup(signupRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DUPLICATE_DATA.getCode());

        then(memberMapper).should().selectByLoginId(signupRequest.getLoginId());
        then(memberMapper).should(never()).insert(any(Member.class));
    }

    @Test
    @DisplayName("회원가입 실패 - 중복 이메일")
    void signup_Fail_DuplicateEmail() {
        // Given
        given(memberMapper.selectByLoginId(anyString())).willReturn(Optional.empty());
        given(memberMapper.selectByEmail(anyString())).willReturn(Optional.of(member));

        // When & Then
        assertThatThrownBy(() -> memberService.signup(signupRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DUPLICATE_DATA.getCode());

        then(memberMapper).should().selectByLoginId(signupRequest.getLoginId());
        then(memberMapper).should().selectByEmail(signupRequest.getEmail());
        then(memberMapper).should(never()).insert(any(Member.class));
    }

    @Test
    @DisplayName("로그인 성공")
    void login_Success() {
        // Given
        given(memberMapper.selectByLoginId(anyString())).willReturn(Optional.of(member));
        given(passwordEncoder.matches(anyString(), anyString())).willReturn(true);
        given(jwtTokenProvider.generateToken(anyLong(), anyString(), anyString()))
                .willReturn("mock-jwt-token");
        given(memberMapper.selectResponseById(anyLong())).willReturn(Optional.of(memberResponse));

        // When
        MemberLoginResponse result = memberService.login(loginRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAccessToken()).isEqualTo("mock-jwt-token");
        assertThat(result.getTokenType()).isEqualTo("Bearer");
        assertThat(result.getMember()).isNotNull();
        assertThat(result.getMember().getLoginId()).isEqualTo(member.getLoginId());

        then(memberMapper).should().selectByLoginId(loginRequest.getLoginId());
        then(passwordEncoder).should().matches(loginRequest.getPassword(), member.getPassword());
        then(jwtTokenProvider).should().generateToken(member.getId(), member.getLoginId(), member.getEmail());
        then(memberMapper).should().selectResponseById(member.getId());
    }

    @Test
    @DisplayName("로그인 실패 - 존재하지 않는 사용자")
    void login_Fail_UserNotFound() {
        // Given
        given(memberMapper.selectByLoginId(anyString())).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> memberService.login(loginRequest))
                .isInstanceOf(UnauthorizedException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_CREDENTIALS.getCode());

        then(memberMapper).should().selectByLoginId(loginRequest.getLoginId());
        then(passwordEncoder).should(never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("로그인 실패 - 비밀번호 불일치")
    void login_Fail_InvalidPassword() {
        // Given
        given(memberMapper.selectByLoginId(anyString())).willReturn(Optional.of(member));
        given(passwordEncoder.matches(anyString(), anyString())).willReturn(false);

        // When & Then
        assertThatThrownBy(() -> memberService.login(loginRequest))
                .isInstanceOf(UnauthorizedException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.INVALID_CREDENTIALS.getCode());

        then(memberMapper).should().selectByLoginId(loginRequest.getLoginId());
        then(passwordEncoder).should().matches(loginRequest.getPassword(), member.getPassword());
        then(jwtTokenProvider).should(never()).generateToken(anyLong(), anyString(), anyString());
    }

    @Test
    @DisplayName("내 정보 조회 성공")
    void getMe_Success() {
        // Given
        Long memberId = 1L;
        given(memberMapper.selectResponseById(anyLong())).willReturn(Optional.of(memberResponse));

        // When
        MemberResponse result = memberService.getMe(memberId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(memberId);
        assertThat(result.getLoginId()).isEqualTo(memberResponse.getLoginId());

        then(memberMapper).should().selectResponseById(memberId);
    }

    @Test
    @DisplayName("내 정보 조회 실패 - 존재하지 않는 회원")
    void getMe_Fail_UserNotFound() {
        // Given
        Long memberId = 999L;
        given(memberMapper.selectResponseById(anyLong())).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> memberService.getMe(memberId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        then(memberMapper).should().selectResponseById(memberId);
    }

    @Test
    @DisplayName("내 정보 수정 성공")
    void updateMe_Success() {
        // Given
        Long memberId = 1L;
        given(memberMapper.selectById(anyLong())).willReturn(Optional.of(member));
        given(memberMapper.selectByEmail(anyString())).willReturn(Optional.empty());
        given(memberMapper.update(any(Member.class))).willReturn(1);
        given(memberMapper.selectResponseById(anyLong())).willReturn(Optional.of(memberResponse));

        // When
        MemberResponse result = memberService.updateMe(memberId, updateRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(memberId);

        then(memberMapper).should().selectById(memberId);
        then(memberMapper).should().selectByEmail(updateRequest.getEmail());
        then(memberMapper).should().update(any(Member.class));
        then(memberMapper).should().selectResponseById(memberId);
    }

    @Test
    @DisplayName("내 정보 수정 실패 - 중복 이메일")
    void updateMe_Fail_DuplicateEmail() {
        // Given
        Long memberId = 1L;
        Member anotherMember = new Member();
        anotherMember.setId(2L);
        anotherMember.setEmail("updated@example.com");

        given(memberMapper.selectById(anyLong())).willReturn(Optional.of(member));
        given(memberMapper.selectByEmail(anyString())).willReturn(Optional.of(anotherMember));

        // When & Then
        assertThatThrownBy(() -> memberService.updateMe(memberId, updateRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DUPLICATE_DATA.getCode());

        then(memberMapper).should().selectById(memberId);
        then(memberMapper).should().selectByEmail(updateRequest.getEmail());
        then(memberMapper).should(never()).update(any(Member.class));
    }

    @Test
    @DisplayName("회원 탈퇴 성공")
    void deleteMe_Success() {
        // Given
        Long memberId = 1L;
        given(memberMapper.selectById(anyLong())).willReturn(Optional.of(member));
        given(memberMapper.deleteById(anyLong())).willReturn(1);

        // When
        memberService.deleteMe(memberId);

        // Then
        then(memberMapper).should().selectById(memberId);
        then(memberMapper).should().deleteById(memberId);
    }

    @Test
    @DisplayName("회원 탈퇴 실패 - 존재하지 않는 회원")
    void deleteMe_Fail_UserNotFound() {
        // Given
        Long memberId = 999L;
        given(memberMapper.selectById(anyLong())).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> memberService.deleteMe(memberId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", ResponseCode.DATA_NOT_FOUND.getCode());

        then(memberMapper).should().selectById(memberId);
        then(memberMapper).should(never()).deleteById(anyLong());
    }
}
