CREATE TABLE `user_action`
(
    `action_id`    int                                                          NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    `post_id`      varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '帖子ID',
    `post_user_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '帖子用户ID',
    `comment_id`   int                                                          NOT NULL DEFAULT '0' COMMENT '评论ID',
    `action_type`  tinyint(1) NOT NULL COMMENT '0:评论喜欢点赞 1:讨厌评论 2:帖子点赞 3:帖子收藏 ',
    `user_id`      varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户ID',
    `action_time`  datetime                                                     NOT NULL COMMENT '操作时间',
    PRIMARY KEY (`action_id`) USING BTREE,
    UNIQUE KEY `idx_key_video_comment_type_user` (`post_id`,`comment_id`,`action_type`,`user_id`) USING BTREE,
    KEY            `idx_post_id` (`post_id`) USING BTREE,
    KEY            `idx_user_id` (`user_id`) USING BTREE,
    KEY            `idx_type` (`action_type`) USING BTREE,
    KEY            `idx_action_time` (`action_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=87 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户行为 点赞、评论';