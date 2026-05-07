package com.lovenest.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lovenest.model.entity.LoveLetter;

public interface LoveLetterService extends IService<LoveLetter> {
    Long countByUserId(Long userId);
}
