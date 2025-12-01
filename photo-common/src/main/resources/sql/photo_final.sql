CREATE TABLE `photo_final`
(
    `photo_id`    int NOT NULL AUTO_INCREMENT COMMENT '成片id',
    `order_id`    int                                                           DEFAULT NULL COMMENT '订单id',
    `file_path`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '成片文件路径',
    `upload_time` datetime                                                      DEFAULT NULL COMMENT '上传时间',
    PRIMARY KEY (`photo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='成片表';