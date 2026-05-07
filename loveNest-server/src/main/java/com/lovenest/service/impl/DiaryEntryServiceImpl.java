package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.DiaryEntryMapper;
import com.lovenest.model.entity.DiaryEntry;
import com.lovenest.service.DiaryEntryService;
import org.springframework.stereotype.Service;

@Service
public class DiaryEntryServiceImpl extends ServiceImpl<DiaryEntryMapper, DiaryEntry> implements DiaryEntryService {
}
