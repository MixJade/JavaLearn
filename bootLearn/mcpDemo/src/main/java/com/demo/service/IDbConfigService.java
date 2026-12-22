package com.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.entity.DbConfig;

/**
 * 数据库配置表 服务类
 *
 * @author MixJade
 * @since 2026-12-22
 */
public interface IDbConfigService extends IService<DbConfig> {
    /**
     * 保存一条数据库配置
     *
     * @param config 数据库配置
     * @return 保存后的主键 ID
     */
    Integer saveReId(DbConfig config);
}
