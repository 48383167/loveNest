package com.lovenest.controller;

import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.entity.ShareToken;
import com.lovenest.service.ShareTokenService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/share")
@RequiredArgsConstructor
public class ShareController {

    private final ShareTokenService shareTokenService;

    @PostMapping("/create")
    public Result<Map<String, Object>> create(HttpServletRequest request, @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        // disable existing active tokens
        List<ShareToken> existing = shareTokenService.lambdaQuery()
                .eq(ShareToken::getUserId, userId)
                .eq(ShareToken::getStatus, 1)
                .list();
        for (ShareToken st : existing) {
            st.setStatus(0);
            shareTokenService.updateById(st);
        }
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String password = body.getOrDefault("password", "");
        long expireDays = body.containsKey("expireDays") ? Long.parseLong(body.get("expireDays")) : 30L;

        ShareToken shareToken = new ShareToken();
        shareToken.setUserId(userId);
        shareToken.setToken(token);
        shareToken.setPassword(password.isEmpty() ? "" : password);
        shareToken.setExpiresAt(expireDays <= 0 ? null : LocalDateTime.now().plusDays(expireDays));
        shareToken.setViewCount(0L);
        shareToken.setStatus(1);
        shareTokenService.save(shareToken);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("shareUrl", "/share/" + token);
        result.put("expiresAt", shareToken.getExpiresAt());
        return Result.success(result);
    }

    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrent(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        ShareToken st = shareTokenService.lambdaQuery()
                .eq(ShareToken::getUserId, userId)
                .eq(ShareToken::getStatus, 1)
                .one();
        if (st == null) {
            return Result.success(null);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("token", st.getToken());
        result.put("shareUrl", "/share/" + st.getToken());
        result.put("expiresAt", st.getExpiresAt());
        result.put("viewCount", st.getViewCount());
        result.put("hasPassword", st.getPassword() != null && !st.getPassword().isEmpty());
        return Result.success(result);
    }

    @DeleteMapping("/current")
    public Result<Void> disable(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        ShareToken st = shareTokenService.lambdaQuery()
                .eq(ShareToken::getUserId, userId)
                .eq(ShareToken::getStatus, 1)
                .one();
        if (st != null) {
            st.setStatus(0);
            shareTokenService.updateById(st);
        }
        return Result.success();
    }
}
