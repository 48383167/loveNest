package com.lovenest.controller;

import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.dto.CapsuleDTO;
import com.lovenest.model.entity.TimeCapsule;
import com.lovenest.model.entity.User;
import com.lovenest.model.vo.CapsuleVO;
import com.lovenest.service.TimeCapsuleService;
import com.lovenest.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/capsules")
@RequiredArgsConstructor
public class CapsuleController {

    private final TimeCapsuleService capsuleService;
    private final UserService userService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody CapsuleDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        TimeCapsule entity = new TimeCapsule();
        entity.setUserId(userId);
        entity.setAuthorId(userId);
        entity.setTitle(dto.getTitle());
        entity.setContent(dto.getContent());
        entity.setPhotoUrl(dto.getPhotoUrl());
        entity.setUnlockDate(dto.getUnlockDate());
        entity.setIsUnlocked(0);
        capsuleService.save(entity);
        return Result.success();
    }

    @GetMapping
    public Result<List<CapsuleVO>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        LocalDate today = LocalDate.now();
        List<TimeCapsule> list = capsuleService.lambdaQuery()
                .eq(TimeCapsule::getUserId, userId)
                .orderByDesc(TimeCapsule::getCreateTime)
                .list();
        List<CapsuleVO> vos = list.stream().map(c -> {
            User author = userService.getById(c.getAuthorId());
            boolean unlocked = c.getUnlockDate() != null && !today.isBefore(c.getUnlockDate());
            long daysUntilUnlock = c.getUnlockDate() != null
                    ? ChronoUnit.DAYS.between(today, c.getUnlockDate()) : 0;
            return CapsuleVO.builder()
                    .id(c.getId())
                    .authorId(c.getAuthorId())
                    .authorNickname(author != null ? author.getNickname() : null)
                    .title(c.getTitle())
                    .content(unlocked ? c.getContent() : "***内容尚未解锁***")
                    .photoUrl(unlocked ? c.getPhotoUrl() : null)
                    .unlockDate(c.getUnlockDate())
                    .isUnlocked(unlocked ? 1 : 0)
                    .daysUntilUnlock(daysUntilUnlock)
                    .createTime(c.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
        return Result.success(vos);
    }

    @GetMapping("/{id}")
    public Result<CapsuleVO> getById(@PathVariable Long id) {
        TimeCapsule c = capsuleService.getById(id);
        if (c == null) {
            throw new BusinessException("胶囊不存在");
        }
        LocalDate today = LocalDate.now();
        boolean unlocked = c.getUnlockDate() != null && !today.isBefore(c.getUnlockDate());
        long daysUntilUnlock = c.getUnlockDate() != null
                ? ChronoUnit.DAYS.between(today, c.getUnlockDate()) : 0;
        User author = userService.getById(c.getAuthorId());
        return Result.success(CapsuleVO.builder()
                .id(c.getId())
                .authorId(c.getAuthorId())
                .authorNickname(author != null ? author.getNickname() : null)
                .title(c.getTitle())
                .content(unlocked ? c.getContent() : "***内容尚未解锁***")
                .photoUrl(unlocked ? c.getPhotoUrl() : null)
                .unlockDate(c.getUnlockDate())
                .isUnlocked(unlocked ? 1 : 0)
                .daysUntilUnlock(daysUntilUnlock)
                .createTime(c.getCreateTime())
                .build());
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        capsuleService.removeById(id);
        return Result.success();
    }
}
