CREATE TABLE `post_info`
(
    `post_id`       int NOT NULL AUTO_INCREMENT COMMENT '帖子id',
    `user_id`       int                                                          DEFAULT NULL COMMENT '用户id',
    `title`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '标题',
    `tags`          varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '标签',
    `content`       varchar(255)                                                 DEFAULT NULL COMMENT '内容',
    `category_id`   int                                                          DEFAULT NULL COMMENT '分类id',
    `post_time`     datetime                                                     DEFAULT NULL COMMENT '发布时间',
    `ip_address`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '发布ip',
    `like_count`    int                                                          DEFAULT NULL COMMENT '点赞数',
    `comment_count` int                                                          DEFAULT NULL COMMENT '评论数',
    `collect_count` int                                                          DEFAULT '0' COMMENT '收藏数',
    `heat` double (10,2) DEFAULT '0.00',
    PRIMARY KEY (`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='帖子表';