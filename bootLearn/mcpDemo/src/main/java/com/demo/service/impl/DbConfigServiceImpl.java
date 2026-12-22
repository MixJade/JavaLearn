package com.demo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.mapper.DbConfigMapper;
import com.demo.entity.DbConfig;
import com.demo.service.IDbConfigService;
import org.springframework.stereotype.Service;

/**
 * 数据库配置表 服务类
 *
 * @author MixJade
 * @since 2026-12-22
 */
@Service
public class DbConfigServiceImpl extends ServiceImpl<DbConfigMapper, DbConfig> implements IDbConfigService {

    @Override
    public Integer saveReId(DbConfig config) {
        baseMapper.insert(config);
        return config.getId();
    }
}
