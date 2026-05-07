package com.lovenest.manager;

import com.lovenest.common.BusinessException;
import com.lovenest.model.entity.User;
import com.lovenest.model.vo.LoginVO;
import com.lovenest.model.vo.UserVO;
import com.lovenest.security.JwtUtils;
import com.lovenest.service.ShareTokenService;
import com.lovenest.service.UserService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserManager {

    private final UserService userService;
    private final ShareTokenService shareTokenService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public UserManager(UserService userService,
                       ShareTokenService shareTokenService,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils) {
        this.userService = userService;
        this.shareTokenService = shareTokenService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    public LoginVO register(String username, String password, String nickname) {
        User existing = userService.getByUsername(username);
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        userService.save(user);

        return buildLoginVO(user);
    }

    public LoginVO login(String username, String password) {
        User user = userService.getByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        return buildLoginVO(user);
    }

    public LoginVO refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException("无效的令牌");
        }
        if (!jwtUtils.isRefreshToken(refreshToken)) {
            throw new BusinessException("令牌类型错误");
        }

        Long userId = jwtUtils.getUserIdFromToken(refreshToken);
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        return buildLoginVO(user);
    }

    public UserVO getUserProfile(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        return buildUserVO(user);
    }

    public UserVO updateProfile(Long userId, String nickname, String avatar) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setNickname(nickname == null ? "" : nickname.trim());
        if (avatar != null) {
            user.setAvatar(avatar.trim());
        }
        userService.updateById(user);
        return buildUserVO(user);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.updateById(user);
    }

    private UserVO buildUserVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .createTime(user.getCreateTime())
                .build();
    }

    private LoginVO buildLoginVO(User user) {
        return LoginVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .accessToken(jwtUtils.generateAccessToken(user.getId()))
                .refreshToken(jwtUtils.generateRefreshToken(user.getId()))
                .tokenType("Bearer")
                .build();
    }
}
