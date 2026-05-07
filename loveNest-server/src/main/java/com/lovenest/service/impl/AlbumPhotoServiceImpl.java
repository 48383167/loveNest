package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.AlbumPhotoMapper;
import com.lovenest.model.entity.AlbumPhoto;
import com.lovenest.service.AlbumPhotoService;
import org.springframework.stereotype.Service;

@Service
public class AlbumPhotoServiceImpl extends ServiceImpl<AlbumPhotoMapper, AlbumPhoto> implements AlbumPhotoService {
}
