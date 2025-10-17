package com.vibepay.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.ibatis.type.Alias;

import java.time.LocalDateTime;

/**
 * 회원 Entity
 *
 * @author vibe-pay-team
 * @version 1.0
 * @since 2025-10-15
 */
@Alias("Member")
@Getter
@Setter
@ToString(exclude = "password")
public class Member {

    private Long id;
    private String loginId;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
