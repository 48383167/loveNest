package com.lovenest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.LoveLetterMapper;
import com.lovenest.model.entity.LoveLetter;
import com.lovenest.service.LoveLetterService;
import org.springframework.stereotype.Service;

@Service
public class LoveLetterServiceImpl extends ServiceImpl<LoveLetterMapper, LoveLetter> implements LoveLetterService {

    @Override
    public Long countByUserId(Long userId) {
        LambdaQueryWrapper<LoveLetter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LoveLetter::getUserId, userId);
        return this.count(wrapper);
    }
}
