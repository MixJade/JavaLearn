package com.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.entity.DbConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据库配置 Mapper（MyBatis-Plus BaseMapper，提供基础 CRUD）
 */
@Mapper
public interface DbConfigMapper extends BaseMapper<DbConfig> {
}
