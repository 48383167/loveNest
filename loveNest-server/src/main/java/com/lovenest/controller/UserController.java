package com.lovenest.controller;

import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.manager.UserManager;
import com.lovenest.model.dto.ChangePasswordDTO;
import com.lovenest.model.dto.UpdateProfileDTO;
import com.lovenest.model.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserManager userManager;

    @GetMapping("/profile")
    public Result<UserVO> profile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        return Result.success(userManager.getUserProfile(userId));
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@Valid @RequestBody UpdateProfileDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        return Result.success(userManager.updateProfile(userId, dto.getNickname(), dto.getAvatar()));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        userManager.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }
}
