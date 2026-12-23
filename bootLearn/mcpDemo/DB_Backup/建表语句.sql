-- =====================================================
-- 数据库名称：memo
-- =====================================================
create table db_config
(
    id          int auto_increment comment '主键ID'
        primary key,
    db_name     varchar(100)                       not null comment '数据库名称（别名，如：本地MySQL）',
    db_url      varchar(500)                       not null comment 'JDBC连接URL',
    username    varchar(100)                       not null comment '用户名',
    password    varchar(200)                       not null comment '密码',
    db_type     varchar(20)                        not null comment '数据库类型：mysql/oracle',
    create_time datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '数据库配置表';

-- 示例数据（可选）：可通过 save_db_config 工具写入，也可直接 INSERT
INSERT INTO db_config (db_name, db_url, username, password, db_type)
VALUES ('本地MySQL-play', 'jdbc:mysql://localhost:3306/play?useSSL=false&serverTimezone=Asia/Shanghai', 'root', 'MC@:(==ni2024',
        'mysql');
