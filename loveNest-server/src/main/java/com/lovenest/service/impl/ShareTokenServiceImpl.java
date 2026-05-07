package com.lovenest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.ShareTokenMapper;
import com.lovenest.model.entity.ShareToken;
import com.lovenest.service.ShareTokenService;
import org.springframework.stereotype.Service;

@Service
public class ShareTokenServiceImpl extends ServiceImpl<ShareTokenMapper, ShareToken> implements ShareTokenService {

    @Override
    public ShareToken getByToken(String token) {
        LambdaQueryWrapper<ShareToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShareToken::getToken, token);
        return this.getOne(wrapper);
    }
}
