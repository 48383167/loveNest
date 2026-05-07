package com.lovenest.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lovenest.model.entity.User;

public interface UserService extends IService<User> {
    User getByUsername(String username);
}
