package com.lovenest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.manager.MomentManager;
import com.lovenest.model.dto.MomentDTO;
import com.lovenest.model.entity.Moment;
import com.lovenest.model.entity.MomentPhoto;
import com.lovenest.model.entity.User;
import com.lovenest.model.vo.MomentVO;
import com.lovenest.service.MomentPhotoService;
import com.lovenest.service.MomentService;
import com.lovenest.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/moments")
@RequiredArgsConstructor
public class MomentController {

    private final MomentManager momentManager;
    private final MomentService momentService;
    private final MomentPhotoService momentPhotoService;
    private final UserService userService;

    @PostMapping
    public Result<MomentVO> create(@Valid @RequestBody MomentDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        return Result.success(momentManager.createMoment(dto, userId, userId));
    }

    @GetMapping
    public Result<Page<MomentVO>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String mood,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) LocalDate startDate,
                                        @RequestParam(required = false) LocalDate endDate,
                                        HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        return Result.success(momentManager.getMoments(userId, page, size, mood, keyword, startDate, endDate));
    }

    @GetMapping("/{id}")
    public Result<MomentVO> getById(@PathVariable Long id) {
        Moment moment = momentService.getById(id);
        if (moment == null) {
            throw new BusinessException("动态不存在");
        }
        List<MomentPhoto> photos = momentPhotoService.lambdaQuery()
                .eq(MomentPhoto::getMomentId, id)
                .list();
        List<String> photoUrls = photos.stream().map(MomentPhoto::getUrl).collect(Collectors.toList());
        User author = userService.getById(moment.getAuthorId());

        MomentVO vo = MomentVO.builder()
                .id(moment.getId())
                .authorId(moment.getAuthorId())
                .authorNickname(author != null ? author.getNickname() : null)
                .authorAvatar(author != null ? author.getAvatar() : null)
                .content(moment.getContent())
                .mood(moment.getMood())
                .location(moment.getLocation())
                .longitude(moment.getLongitude())
                .latitude(moment.getLatitude())
                .momentDate(moment.getMomentDate())
                .photos(photoUrls)
                .createTime(moment.getCreateTime())
                .build();
        return Result.success(vo);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        Moment moment = momentService.getById(id);
        if (moment == null) {
            throw new BusinessException("动态不存在");
        }
        if (!moment.getAuthorId().equals(userId)) {
            throw new BusinessException("无权删除");
        }
        momentPhotoService.lambdaUpdate()
                .eq(MomentPhoto::getMomentId, id)
                .remove();
        momentService.removeById(id);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody MomentDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        Moment moment = momentService.getById(id);
        if (moment == null) {
            throw new BusinessException("动态不存在");
        }
        if (!moment.getAuthorId().equals(userId)) {
            throw new BusinessException("无权修改");
        }
        moment.setContent(dto.getContent());
        moment.setMood(dto.getMood());
        moment.setLocation(dto.getLocation());
        moment.setLongitude(dto.getLongitude());
        moment.setLatitude(dto.getLatitude());
        if (dto.getMomentDate() != null) {
            moment.setMomentDate(dto.getMomentDate());
        }
        momentService.updateById(moment);

        momentPhotoService.lambdaUpdate()
                .eq(MomentPhoto::getMomentId, id)
                .remove();
        if (dto.getPhotos() != null && !dto.getPhotos().isEmpty()) {
            for (String url : dto.getPhotos()) {
                MomentPhoto photo = new MomentPhoto();
                photo.setMomentId(id);
                photo.setUrl(url);
                momentPhotoService.save(photo);
            }
        }
        return Result.success();
    }
}
