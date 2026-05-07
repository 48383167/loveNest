package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.TimeCapsuleMapper;
import com.lovenest.model.entity.TimeCapsule;
import com.lovenest.service.TimeCapsuleService;
import org.springframework.stereotype.Service;

@Service
public class TimeCapsuleServiceImpl extends ServiceImpl<TimeCapsuleMapper, TimeCapsule> implements TimeCapsuleService {
}
