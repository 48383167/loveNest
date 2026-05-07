package com.lovenest.controller;

import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.dto.WishDTO;
import com.lovenest.model.entity.User;
import com.lovenest.model.entity.WishItem;
import com.lovenest.model.vo.WishVO;
import com.lovenest.service.UserService;
import com.lovenest.service.WishItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/wishes")
@RequiredArgsConstructor
public class WishController {

    private final WishItemService wishItemService;
    private final UserService userService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody WishDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        WishItem entity = new WishItem();
        entity.setUserId(userId);
        entity.setProposerId(userId);
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setCategory(dto.getCategory());
        entity.setPriority(dto.getPriority());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : "todo");
        wishItemService.save(entity);
        return Result.success();
    }

    @GetMapping
    public Result<List<WishVO>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        List<WishItem> list = wishItemService.lambdaQuery()
                .eq(WishItem::getUserId, userId)
                .orderByDesc(WishItem::getCreateTime)
                .list();
        List<WishVO> vos = list.stream().map(w -> {
            User proposer = userService.getById(w.getProposerId());
            return WishVO.builder()
                    .id(w.getId())
                    .proposerId(w.getProposerId())
                    .proposerNickname(proposer != null ? proposer.getNickname() : null)
                    .title(w.getTitle())
                    .description(w.getDescription())
                    .category(w.getCategory())
                    .priority(w.getPriority())
                    .status(w.getStatus())
                    .createTime(w.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
        return Result.success(vos);
    }

    @GetMapping("/{id}")
    public Result<WishVO> getById(@PathVariable Long id) {
        WishItem w = wishItemService.getById(id);
        if (w == null) {
            throw new BusinessException("心愿不存在");
        }
        User proposer = userService.getById(w.getProposerId());
        return Result.success(WishVO.builder()
                .id(w.getId())
                .proposerId(w.getProposerId())
                .proposerNickname(proposer != null ? proposer.getNickname() : null)
                .title(w.getTitle())
                .description(w.getDescription())
                .category(w.getCategory())
                .priority(w.getPriority())
                .status(w.getStatus())
                .createTime(w.getCreateTime())
                .build());
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody WishDTO dto) {
        WishItem entity = wishItemService.getById(id);
        if (entity == null) {
            throw new BusinessException("心愿不存在");
        }
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setCategory(dto.getCategory());
        entity.setPriority(dto.getPriority());
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        wishItemService.updateById(entity);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null) {
            throw new BusinessException("状态不能为空");
        }
        WishItem entity = wishItemService.getById(id);
        if (entity == null) {
            throw new BusinessException("心愿不存在");
        }
        entity.setStatus(status);
        wishItemService.updateById(entity);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        wishItemService.removeById(id);
        return Result.success();
    }
}
