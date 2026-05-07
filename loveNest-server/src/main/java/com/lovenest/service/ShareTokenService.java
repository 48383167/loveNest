package com.lovenest.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lovenest.model.entity.ShareToken;

public interface ShareTokenService extends IService<ShareToken> {
    ShareToken getByToken(String token);
}
