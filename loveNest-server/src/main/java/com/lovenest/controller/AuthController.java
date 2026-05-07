package com.lovenest.controller;

import com.lovenest.common.Result;
import com.lovenest.manager.UserManager;
import com.lovenest.model.dto.LoginDTO;
import com.lovenest.model.dto.RegisterDTO;
import com.lovenest.model.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserManager userManager;

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(userManager.register(dto.getUsername(), dto.getPassword(), dto.getNickname()));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userManager.login(dto.getUsername(), dto.getPassword()));
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        return Result.success(userManager.refreshToken(refreshToken));
    }
}
