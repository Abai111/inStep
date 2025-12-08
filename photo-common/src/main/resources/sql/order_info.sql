CREATE TABLE `order_info`
(
    `order_id`     int NOT NULL AUTO_INCREMENT COMMENT '订单id',
    `post_id`      int      DEFAULT NULL COMMENT '发布者id',
    `receiver_id`  int      DEFAULT NULL COMMENT '接受者id',
    `wanted_id`    int      DEFAULT NULL COMMENT '需求id',
    `order_status` tinyint(1) DEFAULT NULL COMMENT '订单状态 0：待付款 1：待拍摄 2：拍摄中 3：已完成 4：已取消',
    `create_time`  datetime DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单表';