package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.AnniversaryMapper;
import com.lovenest.model.entity.Anniversary;
import com.lovenest.service.AnniversaryService;
import org.springframework.stereotype.Service;

@Service
public class AnniversaryServiceImpl extends ServiceImpl<AnniversaryMapper, Anniversary> implements AnniversaryService {
}
