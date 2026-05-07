package com.lovenest.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.lovenest.common.Constants;
import com.lovenest.model.entity.Album;
import com.lovenest.model.entity.Moment;
import com.lovenest.model.entity.WishItem;
import com.lovenest.model.vo.TreeStateVO;
import com.lovenest.service.AlbumPhotoService;
import com.lovenest.service.AlbumService;
import com.lovenest.service.LoveLetterService;
import com.lovenest.service.MomentService;
import com.lovenest.service.WishItemService;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class TreeManager {

    private static final int[] STAGE_THRESHOLDS = {0, 1, 6, 21, 51};
    private static final int[] STAGE_CODES = {
            Constants.TREE_STAGE_SEED,
            Constants.TREE_STAGE_SPROUT,
            Constants.TREE_STAGE_GROWING,
            Constants.TREE_STAGE_BLOOMING,
            Constants.TREE_STAGE_FRUIT
    };
    private static final String[] STAGE_NAMES = {"种子", "萌芽", "成长", "开花", "结果"};
    private static final String[] STAGE_COLORS = {"#8B4513", "#90EE90", "#228B22", "#FF69B4", "#FF6347"};

    private final MomentService momentService;
    private final LoveLetterService loveLetterService;
    private final WishItemService wishItemService;
    private final AlbumService albumService;
    private final AlbumPhotoService albumPhotoService;

    public TreeManager(MomentService momentService,
                       LoveLetterService loveLetterService,
                       WishItemService wishItemService,
                       AlbumService albumService,
                       AlbumPhotoService albumPhotoService) {
        this.momentService = momentService;
        this.loveLetterService = loveLetterService;
        this.wishItemService = wishItemService;
        this.albumService = albumService;
        this.albumPhotoService = albumPhotoService;
    }

    public TreeStateVO getTreeState(Long userId) {
        long totalMoments = momentService.countByUserId(userId);
        long totalLetters = loveLetterService.countByUserId(userId);
        List<Long> albumIds = albumService.lambdaQuery()
                .eq(Album::getUserId, userId)
                .list()
                .stream().map(Album::getId).collect(Collectors.toList());
        long totalPhotos = albumIds.isEmpty() ? 0 :
                albumPhotoService.lambdaQuery().in(com.lovenest.model.entity.AlbumPhoto::getAlbumId, albumIds).count();
        long totalWishes = wishItemService.count(
                new LambdaQueryWrapper<WishItem>().eq(WishItem::getUserId, userId));
        long wishDoneCount = wishItemService.count(
                new LambdaQueryWrapper<WishItem>()
                        .eq(WishItem::getUserId, userId)
                        .eq(WishItem::getStatus, "done"));

        // Compute togetherDays from earliest moment date
        long togetherDays = 0;
        Moment earliestMoment = momentService.lambdaQuery()
                .eq(Moment::getUserId, userId)
                .orderByAsc(Moment::getCreateTime)
                .last("LIMIT 1")
                .one();
        if (earliestMoment != null && earliestMoment.getCreateTime() != null) {
            togetherDays = ChronoUnit.DAYS.between(earliestMoment.getCreateTime().toLocalDate(), LocalDate.now());
        }

        int stageIndex = determineStageIndex(totalMoments);
        int currentStage = STAGE_CODES[stageIndex];

        long nextMilestone = 0;
        String nextMilestoneName = null;
        if (stageIndex < STAGE_THRESHOLDS.length - 1) {
            nextMilestone = STAGE_THRESHOLDS[stageIndex + 1] - totalMoments;
            nextMilestoneName = STAGE_NAMES[stageIndex + 1];
        }

        return TreeStateVO.builder()
                .stage(currentStage)
                .stageName(STAGE_NAMES[stageIndex])
                .totalMoments(totalMoments)
                .totalLetters(totalLetters)
                .totalPhotos(totalPhotos)
                .totalWishes(totalWishes)
                .wishDoneCount((int) wishDoneCount)
                .togetherDays(togetherDays)
                .nextMilestone(nextMilestone)
                .nextMilestoneName(nextMilestoneName)
                .treeColor(STAGE_COLORS[stageIndex])
                .build();
    }

    private int determineStageIndex(long totalMoments) {
        for (int i = STAGE_THRESHOLDS.length - 1; i >= 0; i--) {
            if (totalMoments >= STAGE_THRESHOLDS[i]) {
                return i;
            }
        }
        return 0;
    }
}
