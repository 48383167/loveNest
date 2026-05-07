package com.lovenest.controller;

import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.dto.AnniversaryDTO;
import com.lovenest.model.entity.Anniversary;
import com.lovenest.model.vo.AnniversaryVO;
import com.lovenest.service.AnniversaryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/anniversaries")
@RequiredArgsConstructor
public class AnniversaryController {

    private final AnniversaryService anniversaryService;

    private AnniversaryVO toVO(Anniversary a) {
        LocalDate today = LocalDate.now();
        LocalDate date = a.getDate();
        LocalDate thisYear = LocalDate.of(today.getYear(), date.getMonth(), date.getDayOfMonth());
        long daysUntil = ChronoUnit.DAYS.between(today, thisYear);
        if (daysUntil < 0) {
            daysUntil = ChronoUnit.DAYS.between(today, thisYear.plusYears(1));
        }
        long daysSince = ChronoUnit.DAYS.between(date, today);
        return AnniversaryVO.builder()
                .id(a.getId())
                .title(a.getTitle())
                .type(a.getType())
                .date(a.getDate())
                .description(a.getDescription())
                .daysUntil(daysUntil)
                .daysSince(daysSince)
                .isToday(daysUntil == 0)
                .build();
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody AnniversaryDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        Anniversary entity = new Anniversary();
        entity.setUserId(userId);
        entity.setTitle(dto.getTitle());
        entity.setType(dto.getType());
        entity.setDate(dto.getDate());
        entity.setDescription(dto.getDescription());
        anniversaryService.save(entity);
        return Result.success();
    }

    @GetMapping
    public Result<List<AnniversaryVO>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        List<Anniversary> list = anniversaryService.lambdaQuery()
                .eq(Anniversary::getUserId, userId)
                .orderByAsc(Anniversary::getDate)
                .list();
        List<AnniversaryVO> vos = list.stream().map(this::toVO).collect(Collectors.toList());
        return Result.success(vos);
    }

    @GetMapping("/{id}")
    public Result<AnniversaryVO> getById(@PathVariable Long id) {
        Anniversary a = anniversaryService.getById(id);
        if (a == null) {
            throw new BusinessException("纪念日不存在");
        }
        return Result.success(toVO(a));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AnniversaryDTO dto) {
        Anniversary entity = anniversaryService.getById(id);
        if (entity == null) {
            throw new BusinessException("纪念日不存在");
        }
        entity.setTitle(dto.getTitle());
        entity.setType(dto.getType());
        entity.setDate(dto.getDate());
        entity.setDescription(dto.getDescription());
        anniversaryService.updateById(entity);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        anniversaryService.removeById(id);
        return Result.success();
    }
}
