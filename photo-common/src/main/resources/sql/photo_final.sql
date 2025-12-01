CREATE TABLE `photo_final`
(
    `photo_id`  int NOT NULL,
    `wanted_id` int                                                           DEFAULT NULL,
    `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
    PRIMARY KEY (`photo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;