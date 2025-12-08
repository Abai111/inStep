CREATE TABLE `user_info`
(
    `user_id`             int NOT NULL AUTO_INCREMENT COMMENT '用户id',
    `nick_name`           varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  DEFAULT NULL COMMENT '昵称',
    `avatar`              varchar(255)                                                  DEFAULT NULL COMMENT '头像',
    `phone`               varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  DEFAULT NULL COMMENT '手机号',
    `password`            varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  DEFAULT NULL COMMENT '密码',
    `sex`                 tinyint(1) DEFAULT NULL COMMENT '0:女 1：男 2：未知',
    `identify`            tinyint(1) DEFAULT '1' COMMENT '0:模特 1:摄影',
    `person_introduction` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '个人介绍',
    `last_login_ip`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  DEFAULT NULL COMMENT '最后登录ip',
    `last_login_time`     datetime                                                      DEFAULT NULL COMMENT '最后登录时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';