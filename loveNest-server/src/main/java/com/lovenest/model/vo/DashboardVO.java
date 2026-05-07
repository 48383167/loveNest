package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardVO {
    private TreeStateVO treeState;
    private List<MomentVO> recentMoments;
    private UserVO userInfo;
}
