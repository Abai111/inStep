CREATE TABLE `wanted_image`
(
    `image_id`   int NOT NULL AUTO_INCREMENT,
    `wanted_id`  int                                                           DEFAULT NULL,
    `image_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    PRIMARY KEY (`image_id`),
    KEY          `wanted_id` (`wanted_id`),
    CONSTRAINT `wanted_image_ibfk_1` FOREIGN KEY (`wanted_id`) REFERENCES `wanted_info` (`wanted_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;