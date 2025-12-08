CREATE TABLE `wanted_info`
(
    `wanted_id`   int NOT NULL AUTO_INCREMENT COMMENT '需求id',
    `user_id`     int                                                          DEFAULT NULL COMMENT '用户id',
    `title`       varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '标题',
    `tags`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
    `content`     varchar(255)                                                 DEFAULT NULL COMMENT '内容',
    `category_id` int                                                          DEFAULT NULL COMMENT '分类id',
    `need_type`   tinyint(1) DEFAULT NULL COMMENT '需求对象 0：模特 1：摄影',
    `wanted_type` tinyint(1) DEFAULT NULL COMMENT '招募类型 0：互勉 1：接单',
    `status` tinyint(1) DEFAULT NULL COMMENT '招募状态 0：正在招募中 1：招募完毕',
    `ip_address`  varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
    `money` double DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    PRIMARY KEY (`wanted_id`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='需求招募表';