CREATE TABLE `system_notification`
(
    `message_id`         int NOT NULL AUTO_INCREMENT COMMENT '消息id',
    `sender_id`          int          DEFAULT NULL COMMENT '发送者id',
    `receiver_id`        int NOT NULL COMMENT '接收者id',
    `content`            text COMMENT '通知内容',
    `send_time`          datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    `read_status`        tinyint(1) DEFAULT '0' COMMENT '已读状态：0-未读 1-已读',
    `notification_type`  tinyint(1) NOT NULL COMMENT '通知类型：1-系统消息 2-点赞 3-收藏 4-评论 5-关注',
    `related_id`         int          DEFAULT NULL COMMENT '相关ID（如帖子ID、评论ID等）',
    `notification_title` varchar(255) DEFAULT NULL COMMENT '通知标题',
    PRIMARY KEY (`message_id`),
    KEY                  `idx_send_time` (`send_time`),
    KEY                  `idx_notification_type` (`notification_type`),
    KEY                  `idx_related_id` (`related_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统通知表';
