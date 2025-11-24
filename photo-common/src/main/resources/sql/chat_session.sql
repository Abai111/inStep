CREATE TABLE `chat_session`
(
    `session_id`        int NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user1_id`          int NOT NULL COMMENT '用户1ID',
    `user2_id`          int NOT NULL COMMENT '用户2ID',
    `last_message_id`   int      DEFAULT NULL COMMENT '最后一条消息ID',
    `last_message_time` datetime DEFAULT NULL COMMENT '最后消息时间',
    `unread_count1`     int      DEFAULT '0' COMMENT '用户1未读消息数',
    `unread_count2`     int      DEFAULT '0' COMMENT '用户2未读消息数',
    `create_time`       datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `wanted_info_id` int DEFAULT NULL COMMENT '招募信息ID',
    PRIMARY KEY (`session_id`),
    UNIQUE KEY `uk_user_pair` (`user1_id`,`user2_id`),
    KEY                 `idx_user1` (`user1_id`),
    KEY                 `idx_user2` (`user2_id`),
    KEY                 `idx_last_time` (`last_message_time`),
    CONSTRAINT `fk_chat_session_user1` FOREIGN KEY (`user1_id`) REFERENCES `user_info` (`user_id`),
    CONSTRAINT `fk_chat_session_user2` FOREIGN KEY (`user2_id`) REFERENCES `user_info` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='聊天会话表';