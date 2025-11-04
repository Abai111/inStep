CREATE TABLE `post_image`
(
    `image_id`   int NOT NULL AUTO_INCREMENT,
    `post_id`    int                                     DEFAULT NULL,
    `image_path` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
    PRIMARY KEY (`image_id`),
    KEY          `post_id` (`post_id`),
    CONSTRAINT `post_image_ibfk_1` FOREIGN KEY (`post_id`) REFERENCES `post_info` (`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;