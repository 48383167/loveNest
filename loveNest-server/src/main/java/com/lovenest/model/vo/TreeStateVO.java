package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TreeStateVO {
    private Integer stage;
    private String stageName;
    private Long totalMoments;
    private Long totalLetters;
    private Long totalPhotos;
    private Long totalWishes;
    private Integer wishDoneCount;
    private Long togetherDays;
    private Long nextMilestone;
    private String nextMilestoneName;
    private String treeColor;
}
