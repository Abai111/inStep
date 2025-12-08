CREATE TABLE `comment_info`
(
    `comment_id`    int NOT NULL AUTO_INCREMENT COMMENT '评论id',
    `parent_id`     int                                                           DEFAULT NULL COMMENT '父评论id',
    `user_id`       int                                                           DEFAULT NULL COMMENT '用户id',
    `reply_user_id` int                                                           DEFAULT NULL COMMENT '回复用户id',
    `post_id`       int                                                           DEFAULT NULL COMMENT '帖子id',
    `post_user_id`  int                                                           DEFAULT NULL COMMENT '帖子用户id',
    `image`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '图片',
    `content`       varchar(255)                                                  DEFAULT NULL COMMENT '内容',
    `like_count`    int                                                           DEFAULT '0' COMMENT '点赞数',
    `hate_count`    int                                                           DEFAULT '0' COMMENT '讨厌数',
    `post_time`     datetime                                                      DEFAULT NULL COMMENT '发布时间',
    `heat` double (10,2) DEFAULT '0.00' COMMENT '热度值',
    PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论表';