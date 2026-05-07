package com.lovenest.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lovenest.mapper.WishItemMapper;
import com.lovenest.model.entity.WishItem;
import com.lovenest.service.WishItemService;
import org.springframework.stereotype.Service;

@Service
public class WishItemServiceImpl extends ServiceImpl<WishItemMapper, WishItem> implements WishItemService {
}
