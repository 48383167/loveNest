package com.lovenest.model.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileDTO {
    @Size(max = 64, message = "昵称最长64字")
    private String nickname;

    @Size(max = 512, message = "头像地址最长512字")
    private String avatar;
}
