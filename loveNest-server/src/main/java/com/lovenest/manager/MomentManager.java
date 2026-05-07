package com.lovenest.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.lovenest.common.MoodEnum;
import com.lovenest.model.dto.MomentDTO;
import com.lovenest.model.entity.Moment;
import com.lovenest.model.entity.MomentPhoto;
import com.lovenest.model.entity.User;
import com.lovenest.model.vo.MomentVO;
import com.lovenest.service.MomentPhotoService;
import com.lovenest.service.MomentService;
import com.lovenest.service.UserService;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MomentManager {

    private final MomentService momentService;
    private final MomentPhotoService momentPhotoService;
    private final UserService userService;

    public MomentManager(MomentService momentService,
                         MomentPhotoService momentPhotoService,
                         UserService userService) {
        this.momentService = momentService;
        this.momentPhotoService = momentPhotoService;
        this.userService = userService;
    }

    public MomentVO createMoment(MomentDTO dto, Long userId, Long authorId) {
        Moment moment = new Moment();
        moment.setUserId(userId);
        moment.setAuthorId(authorId);
        moment.setContent(dto.getContent());
        moment.setMood(dto.getMood());
        moment.setLocation(dto.getLocation());
        moment.setLongitude(dto.getLongitude());
        moment.setLatitude(dto.getLatitude());
        moment.setMomentDate(dto.getMomentDate() != null ? dto.getMomentDate() : LocalDate.now());
        momentService.save(moment);

        if (dto.getPhotos() != null && !dto.getPhotos().isEmpty()) {
            for (String url : dto.getPhotos()) {
                MomentPhoto photo = new MomentPhoto();
                photo.setMomentId(moment.getId());
                photo.setUrl(url);
                momentPhotoService.save(photo);
            }
        }

        return buildMomentVO(moment);
    }

    public Page<MomentVO> getMoments(Long userId, int page, int size) {
        return getMoments(userId, page, size, null, null, null, null);
    }

    public Page<MomentVO> getMoments(Long userId, int page, int size, String mood, String keyword,
                                     LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<Moment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Moment::getUserId, userId);
        if (mood != null && !mood.isBlank()) {
            wrapper.eq(Moment::getMood, mood);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Moment::getContent, keyword)
                    .or()
                    .like(Moment::getLocation, keyword));
        }
        if (startDate != null) {
            wrapper.ge(Moment::getMomentDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Moment::getMomentDate, endDate);
        }
        wrapper.orderByDesc(Moment::getCreateTime);

        Page<Moment> momentPage = momentService.page(new Page<>(page, size), wrapper);

        List<MomentVO> voList = momentPage.getRecords().stream()
                .map(this::buildMomentVO)
                .collect(Collectors.toList());

        Page<MomentVO> resultPage = new Page<>(momentPage.getCurrent(), momentPage.getSize(), momentPage.getTotal());
        resultPage.setRecords(voList);
        return resultPage;
    }

    private MomentVO buildMomentVO(Moment moment) {
        User author = userService.getById(moment.getAuthorId());

        List<MomentPhoto> photos = momentPhotoService.list(
                new LambdaQueryWrapper<MomentPhoto>().eq(MomentPhoto::getMomentId, moment.getId()));
        List<String> photoUrls = photos.stream()
                .map(MomentPhoto::getUrl)
                .collect(Collectors.toList());

        return MomentVO.builder()
                .id(moment.getId())
                .authorId(moment.getAuthorId())
                .authorNickname(author != null ? author.getNickname() : null)
                .authorAvatar(author != null ? author.getAvatar() : null)
                .content(moment.getContent())
                .mood(moment.getMood())
                .moodColor(MoodEnum.getColorByCode(moment.getMood()))
                .location(moment.getLocation())
                .longitude(moment.getLongitude())
                .latitude(moment.getLatitude())
                .momentDate(moment.getMomentDate())
                .photos(photoUrls)
                .createTime(moment.getCreateTime())
                .build();
    }
}
