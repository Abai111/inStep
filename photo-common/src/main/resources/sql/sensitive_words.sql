CREATE TABLE `sensitive_words`
(
    `id`                     bigint       NOT NULL COMMENT '敏感词ID',
    `word`                   varchar(255) NOT NULL COMMENT '敏感词',
    `level`                  int     DEFAULT '3' COMMENT '级别',
    `interception_quantity`  int     DEFAULT '0' COMMENT '拦截次数',
    `sensitive_words_status` char(1) DEFAULT '0' COMMENT '状态（0 生效，1 停用）',
    PRIMARY KEY (`id`),
    KEY                      `idx_word` (`word`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词表';