package com.lovenest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.dto.DiaryDTO;
import com.lovenest.model.entity.DiaryEntry;
import com.lovenest.model.entity.User;
import com.lovenest.model.vo.DiaryVO;
import com.lovenest.service.DiaryEntryService;
import com.lovenest.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/diary")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryEntryService diaryEntryService;
    private final UserService userService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody DiaryDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        DiaryEntry entity = new DiaryEntry();
        entity.setUserId(userId);
        entity.setAuthorId(userId);
        entity.setContent(dto.getContent());
        entity.setMood(dto.getMood());
        entity.setWeather(dto.getWeather());
        entity.setDiaryDate(dto.getDiaryDate());
        diaryEntryService.save(entity);
        return Result.success();
    }

    @GetMapping
    public Result<Page<DiaryVO>> list(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) LocalDate date,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        var query = diaryEntryService.lambdaQuery()
                .eq(DiaryEntry::getUserId, userId);
        if (date != null) {
            query.eq(DiaryEntry::getDiaryDate, date);
        }
        Page<DiaryEntry> pageResult = query
                .orderByDesc(DiaryEntry::getDiaryDate)
                .page(new Page<>(page, size));

        Page<DiaryVO> voPage = new Page<>(page, size, pageResult.getTotal());
        List<DiaryVO> records = pageResult.getRecords().stream().map(d -> {
            User author = userService.getById(d.getAuthorId());
            return DiaryVO.builder()
                    .id(d.getId())
                    .authorId(d.getAuthorId())
                    .authorNickname(author != null ? author.getNickname() : null)
                    .content(d.getContent())
                    .mood(d.getMood())
                    .weather(d.getWeather())
                    .diaryDate(d.getDiaryDate())
                    .createTime(d.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
        voPage.setRecords(records);
        return Result.success(voPage);
    }

    @GetMapping("/calendar")
    public Result<List<DiaryVO>> calendar(@RequestParam Integer year,
                                          @RequestParam Integer month,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        List<DiaryEntry> list = diaryEntryService.lambdaQuery()
                .eq(DiaryEntry::getUserId, userId)
                .between(DiaryEntry::getDiaryDate, start, end)
                .orderByAsc(DiaryEntry::getDiaryDate)
                .list();
        List<DiaryVO> entries = list.stream()
                .map(d -> {
                    User author = userService.getById(d.getAuthorId());
                    return DiaryVO.builder()
                            .id(d.getId())
                            .authorId(d.getAuthorId())
                            .authorNickname(author != null ? author.getNickname() : null)
                            .content(d.getContent())
                            .mood(d.getMood())
                            .weather(d.getWeather())
                            .diaryDate(d.getDiaryDate())
                            .createTime(d.getCreateTime())
                            .build();
                })
                .collect(Collectors.toList());
        return Result.success(entries);
    }

    @GetMapping("/{id}")
    public Result<DiaryVO> getById(@PathVariable Long id) {
        DiaryEntry d = diaryEntryService.getById(id);
        if (d == null) {
            throw new BusinessException("日记不存在");
        }
        User author = userService.getById(d.getAuthorId());
        return Result.success(DiaryVO.builder()
                .id(d.getId())
                .authorId(d.getAuthorId())
                .authorNickname(author != null ? author.getNickname() : null)
                .content(d.getContent())
                .mood(d.getMood())
                .weather(d.getWeather())
                .diaryDate(d.getDiaryDate())
                .createTime(d.getCreateTime())
                .build());
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DiaryDTO dto) {
        DiaryEntry entity = diaryEntryService.getById(id);
        if (entity == null) {
            throw new BusinessException("日记不存在");
        }
        entity.setContent(dto.getContent());
        entity.setMood(dto.getMood());
        entity.setWeather(dto.getWeather());
        entity.setDiaryDate(dto.getDiaryDate());
        diaryEntryService.updateById(entity);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        diaryEntryService.removeById(id);
        return Result.success();
    }
}
