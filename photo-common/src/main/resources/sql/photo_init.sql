CREATE TABLE `photo_init`
(
    `photo_id`    int NOT NULL AUTO_INCREMENT COMMENT '底片id',
    `order_id`    int                                                           DEFAULT NULL COMMENT '订单id',
    `file_path`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '底片文件路径',
    `is_selected` tinyint(1) DEFAULT 0 COMMENT '是否被模特选中 0:未选中 1:已选中',
    `upload_time` datetime                                                      DEFAULT NULL COMMENT '上传时间',
    PRIMARY KEY (`photo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='底片表';