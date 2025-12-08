CREATE TABLE `formula_params`
(
    `id`              bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '参数ID',
    `param_key`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '参数值',
    `param_info`      text COMMENT '参数含义',
    `param_type`      tinyint DEFAULT NULL COMMENT '参数类型',
    `count_type`      tinyint DEFAULT NULL COMMENT '计算类型',
    `parameter_count` int     DEFAULT NULL COMMENT '参数个数',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公式参数表';