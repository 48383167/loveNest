package com.lovenest.controller;

import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.manager.DashboardManager;
import com.lovenest.model.vo.DashboardVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardManager dashboardManager;

    @GetMapping
    public Result<DashboardVO> dashboard(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        return Result.success(dashboardManager.getDashboard(userId));
    }
}
