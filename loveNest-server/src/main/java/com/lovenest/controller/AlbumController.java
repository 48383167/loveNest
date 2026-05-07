package com.lovenest.controller;

import com.lovenest.common.BusinessException;
import com.lovenest.common.Constants;
import com.lovenest.common.Result;
import com.lovenest.model.dto.AlbumDTO;
import com.lovenest.model.entity.Album;
import com.lovenest.model.entity.AlbumPhoto;
import com.lovenest.model.vo.AlbumVO;
import com.lovenest.service.AlbumPhotoService;
import com.lovenest.service.AlbumService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;
    private final AlbumPhotoService albumPhotoService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody AlbumDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        Album album = new Album();
        album.setUserId(userId);
        album.setName(dto.getName());
        album.setCoverUrl(dto.getCoverUrl());
        album.setDescription(dto.getDescription());
        albumService.save(album);
        return Result.success();
    }

    @GetMapping
    public Result<List<AlbumVO>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.USER_ID_ATTR);
        List<Album> albums = albumService.lambdaQuery()
                .eq(Album::getUserId, userId)
                .orderByDesc(Album::getCreateTime)
                .list();
        List<AlbumVO> vos = albums.stream().map(a -> {
            long count = albumPhotoService.lambdaQuery()
                    .eq(AlbumPhoto::getAlbumId, a.getId())
                    .count();
            return AlbumVO.builder()
                    .id(a.getId())
                    .name(a.getName())
                    .coverUrl(a.getCoverUrl())
                    .description(a.getDescription())
                    .photoCount((int) count)
                    .createTime(a.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
        return Result.success(vos);
    }

    @GetMapping("/{id}")
    public Result<AlbumVO> getById(@PathVariable Long id) {
        Album album = albumService.getById(id);
        if (album == null) {
            throw new BusinessException("相册不存在");
        }
        List<AlbumPhoto> photos = albumPhotoService.lambdaQuery()
                .eq(AlbumPhoto::getAlbumId, id)
                .orderByDesc(AlbumPhoto::getCreateTime)
                .list();
        List<Map<String, Object>> photoItems = photos.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("url", p.getUrl());
            item.put("caption", p.getCaption());
            item.put("createTime", p.getCreateTime());
            return item;
        }).collect(Collectors.toList());
        return Result.success(AlbumVO.builder()
                .id(album.getId())
                .name(album.getName())
                .coverUrl(album.getCoverUrl())
                .description(album.getDescription())
                .photoCount(photoItems.size())
                .photos(photoItems)
                .createTime(album.getCreateTime())
                .build());
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        albumPhotoService.lambdaUpdate()
                .eq(AlbumPhoto::getAlbumId, id)
                .remove();
        albumService.removeById(id);
        return Result.success();
    }

    @PostMapping("/{id}/photos")
    public Result<Void> addPhoto(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String url = body.get("url");
        if (url == null || url.isEmpty()) {
            throw new BusinessException("图片URL不能为空");
        }
        AlbumPhoto photo = new AlbumPhoto();
        photo.setAlbumId(id);
        photo.setUrl(url);
        photo.setCaption(body.getOrDefault("caption", ""));
        albumPhotoService.save(photo);
        return Result.success();
    }
}
