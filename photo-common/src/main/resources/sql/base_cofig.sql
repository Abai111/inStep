CREATE TABLE `base_config`
(
    `id`           bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key`   varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
    `config_value` text COMMENT '配置值',
    `create_by`    varchar(255) DEFAULT NULL,
    `create_time`  datetime     DEFAULT NULL,
    `update_by`    varchar(255) DEFAULT NULL,
    `update_time`  datetime     DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='基础配置表';