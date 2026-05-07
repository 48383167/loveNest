package com.lovenest.manager;

import com.lovenest.model.vo.DashboardVO;
import com.lovenest.model.vo.MomentVO;
import com.lovenest.model.vo.TreeStateVO;
import com.lovenest.model.vo.UserVO;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DashboardManager {

    private final TreeManager treeManager;
    private final MomentManager momentManager;
    private final UserManager userManager;

    public DashboardManager(TreeManager treeManager,
                            MomentManager momentManager,
                            UserManager userManager) {
        this.treeManager = treeManager;
        this.momentManager = momentManager;
        this.userManager = userManager;
    }

    public DashboardVO getDashboard(Long userId) {
        UserVO userInfo = userManager.getUserProfile(userId);
        TreeStateVO treeState = treeManager.getTreeState(userId);
        List<MomentVO> recentMoments = momentManager.getMoments(userId, 1, 5).getRecords();

        return DashboardVO.builder()
                .treeState(treeState)
                .recentMoments(recentMoments)
                .userInfo(userInfo)
                .build();
    }
}
