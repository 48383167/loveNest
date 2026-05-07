package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.MomentPhotoMapper;
import com.lovenest.model.entity.MomentPhoto;
import com.lovenest.service.MomentPhotoService;
import org.springframework.stereotype.Service;

@Service
public class MomentPhotoServiceImpl extends ServiceImpl<MomentPhotoMapper, MomentPhoto> implements MomentPhotoService {
}
