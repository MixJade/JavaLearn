package com.demo.metadata;

/**
 * 数据库类型（目前只支持 Oracle、MySQL）
 */
public enum DbType {

    MYSQL("mysql"),
    ORACLE("oracle");

    /** 类型编码，对应 db_config.db_type 字段 */
    private final String code;

    DbType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * 根据编码解析数据库类型
     *
     * @param code 类型编码，如 mysql / oracle
     * @return 对应的数据库类型
     * @throws IllegalArgumentException 不支持的数据库类型
     */
    public static DbType fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("数据库类型不能为空");
        }
        for (DbType type : values()) {
            if (type.code.equalsIgnoreCase(code.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("不支持的数据库类型: " + code + "（目前仅支持 mysql / oracle）");
    }
}
