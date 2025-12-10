CREATE TABLE `interception_records`
(
    `id`                bigint NOT NULL AUTO_INCREMENT COMMENT '拦截记录ID',
    `interception_type` varchar(64)                                                   DEFAULT NULL COMMENT '类型',
    `interception_id`   bigint                                                        DEFAULT NULL COMMENT '拦截对象ID',
    `interception_text` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '拦截文本',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='拦截记录表';