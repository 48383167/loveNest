package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginVO {
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
}
