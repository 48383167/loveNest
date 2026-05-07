package com.lovenest.controller;

import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.manager.TreeManager;
import com.lovenest.model.vo.TreeStateVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tree")
@RequiredArgsConstructor
public class TreeController {

    private final TreeManager treeManager;

    @GetMapping("/state")
    public Result<TreeStateVO> state(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        return Result.success(treeManager.getTreeState(userId));
    }
}
