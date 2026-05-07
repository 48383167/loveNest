package com.lovenest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.dto.LetterDTO;
import com.lovenest.model.entity.LoveLetter;
import com.lovenest.model.entity.User;
import com.lovenest.model.vo.LetterVO;
import com.lovenest.service.LoveLetterService;
import com.lovenest.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/letters")
@RequiredArgsConstructor
public class LetterController {

    private final LoveLetterService letterService;
    private final UserService userService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody LetterDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        LoveLetter letter = new LoveLetter();
        letter.setUserId(userId);
        letter.setSenderId(userId);
        letter.setTitle(dto.getTitle());
        letter.setContent(dto.getContent());
        letter.setIsSecret(Boolean.TRUE.equals(dto.getIsSecret()) ? 1 : 0);
        letter.setIsRead(0);
        letterService.save(letter);
        return Result.success();
    }

    @GetMapping
    public Result<Page<LetterVO>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        Page<LoveLetter> pageResult = letterService.lambdaQuery()
                .eq(LoveLetter::getUserId, userId)
                .orderByDesc(LoveLetter::getCreateTime)
                .page(new Page<>(page, size));

        Page<LetterVO> voPage = new Page<>(page, size, pageResult.getTotal());
        List<LetterVO> records = pageResult.getRecords().stream().map(l -> {
            User sender = userService.getById(l.getSenderId());
            return LetterVO.builder()
                    .id(l.getId())
                    .senderId(l.getSenderId())
                    .senderNickname(sender != null ? sender.getNickname() : null)
                    .senderAvatar(sender != null ? sender.getAvatar() : null)
                    .title(l.getTitle())
                    .content(l.getContent())
                    .isSecret(l.getIsSecret())
                    .isRead(l.getIsRead())
                    .createTime(l.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
        voPage.setRecords(records);
        return Result.success(voPage);
    }

    @GetMapping("/{id}")
    public Result<LetterVO> getById(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        LoveLetter letter = letterService.getById(id);
        if (letter == null) {
            throw new BusinessException("信件不存在");
        }
        if (!letter.getSenderId().equals(userId) && (letter.getIsRead() == null || letter.getIsRead() == 0)) {
            letter.setIsRead(1);
            letterService.updateById(letter);
        }
        User sender = userService.getById(letter.getSenderId());
        return Result.success(LetterVO.builder()
                .id(letter.getId())
                .senderId(letter.getSenderId())
                .senderNickname(sender != null ? sender.getNickname() : null)
                .senderAvatar(sender != null ? sender.getAvatar() : null)
                .title(letter.getTitle())
                .content(letter.getContent())
                .isSecret(letter.getIsSecret())
                .isRead(letter.getIsRead())
                .createTime(letter.getCreateTime())
                .build());
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        letterService.removeById(id);
        return Result.success();
    }
}
