package com.lovenest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovenest.common.BusinessException;
import com.lovenest.common.Result;
import com.lovenest.manager.DashboardManager;
import com.lovenest.manager.MomentManager;
import com.lovenest.manager.TreeManager;
import com.lovenest.model.entity.ShareToken;
import com.lovenest.model.vo.DashboardVO;
import com.lovenest.model.vo.MomentVO;
import com.lovenest.model.vo.TreeStateVO;
import com.lovenest.service.ShareTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicShareController {

    private final ShareTokenService shareTokenService;
    private final DashboardManager dashboardManager;
    private final TreeManager treeManager;
    private final MomentManager momentManager;

    @PostMapping("/access")
    public Result<Map<String, Object>> access(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String password = body.get("password");
        ShareToken st = shareTokenService.getByToken(token);
        if (st == null || st.getStatus() != 1) {
            throw new BusinessException(404, "分享链接不存在或已失效");
        }
        if (st.getExpiresAt() != null && st.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(403, "分享链接已过期");
        }
        if (st.getPassword() != null && !st.getPassword().isEmpty()) {
            if (password == null || !password.equals(st.getPassword())) {
                throw new BusinessException(401, "密码错误");
            }
        }
        st.setViewCount(st.getViewCount() + 1);
        shareTokenService.updateById(st);

        Map<String, Object> result = new HashMap<>();
        result.put("userId", st.getUserId());
        result.put("validated", true);
        return Result.success(result);
    }

    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard(@RequestParam String token) {
        ShareToken st = validateToken(token);
        return Result.success(dashboardManager.getDashboard(st.getUserId()));
    }

    @GetMapping("/tree")
    public Result<TreeStateVO> getTree(@RequestParam String token) {
        ShareToken st = validateToken(token);
        return Result.success(treeManager.getTreeState(st.getUserId()));
    }

    @GetMapping("/moments")
    public Result<Page<MomentVO>> getMoments(@RequestParam String token,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        ShareToken st = validateToken(token);
        return Result.success(momentManager.getMoments(st.getUserId(), page, size));
    }

    private ShareToken validateToken(String token) {
        ShareToken st = shareTokenService.getByToken(token);
        if (st == null || st.getStatus() != 1)
            throw new BusinessException(404, "分享链接不存在或已失效");
        if (st.getExpiresAt() != null && st.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new BusinessException(403, "分享链接已过期");
        return st;
    }
}
