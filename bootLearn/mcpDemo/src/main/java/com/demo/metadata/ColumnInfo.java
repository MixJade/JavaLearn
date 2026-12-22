package com.demo.metadata;

/**
 * 表字段（列）结构信息
 *
 * @param ordinalPosition 字段序号（从 1 开始）
 * @param columnName      字段名
 * @param typeName        数据库原生类型名，如 VARCHAR / NUMBER / INT
 * @param columnSize      字段长度（字符/字节长度或精度）
 * @param decimalDigits   小数位（非数值类型为 0）
 * @param nullable        是否可空
 * @param columnComment   字段注释
 * @param defaultValue    默认值（无默认值为 null）
 * @param primaryKey      是否主键
 */
public record ColumnInfo(int ordinalPosition, String columnName, String typeName, int columnSize,
                         int decimalDigits, boolean nullable, String columnComment, String defaultValue,
                         boolean primaryKey) {
}
