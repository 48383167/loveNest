package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.AlbumMapper;
import com.lovenest.model.entity.Album;
import com.lovenest.service.AlbumService;
import org.springframework.stereotype.Service;

@Service
public class AlbumServiceImpl extends ServiceImpl<AlbumMapper, Album> implements AlbumService {
}
