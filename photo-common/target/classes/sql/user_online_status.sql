CREATE TABLE `user_online_status`
(
    `user_id`             int NOT NULL COMMENT '用户ID',
    `online_status`       tinyint(1) DEFAULT '0' COMMENT '在线状态：0-离线 1-在线',
    `last_heartbeat_time` datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '最后心跳时间',
    `ip_address`          varchar(45) DEFAULT NULL COMMENT 'IP地址',
    `update_time`         datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    KEY                   `idx_online_status` (`online_status`),
    KEY                   `idx_heartbeat_time` (`last_heartbeat_time`),
    CONSTRAINT `fk_online_status_user` FOREIGN KEY (`user_id`) REFERENCES `user_info` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户在线状态表';