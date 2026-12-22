package com.demo.metadata;

import java.util.List;

/**
 * 表结构信息（一张表的名称、注释及其所有字段）
 *
 * @param tableName    表名
 * @param tableComment 表注释
 * @param columns      字段列表（按序号升序）
 */
public record TableInfo(String tableName, String tableComment, List<ColumnInfo> columns) {
}
