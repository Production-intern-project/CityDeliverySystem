DROP TABLE IF EXISTS `road_edge`;
DROP TABLE IF EXISTS `road_node`;
DROP TABLE IF EXISTS `delivery_order`;
DROP TABLE IF EXISTS `delivery_resource`;
DROP TABLE IF EXISTS `building`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE IF NOT EXISTS `user` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `role` VARCHAR(20) DEFAULT 'ADMIN',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `user` (`username`, `password`, `role`) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'ADMIN');

CREATE TABLE IF NOT EXISTS `building` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `latitude` DOUBLE,
    `longitude` DOUBLE,
    `x` DOUBLE,
    `y` DOUBLE,
    `z` DOUBLE,
    `height` DOUBLE,
    `type` VARCHAR(50),
    `color` VARCHAR(50),
    `is_warehouse` TINYINT(1) DEFAULT 0,
    `is_landmark` TINYINT(1) DEFAULT 0,
    `bbox_min_x` DOUBLE,
    `bbox_min_y` DOUBLE,
    `bbox_min_z` DOUBLE,
    `bbox_max_x` DOUBLE,
    `bbox_max_y` DOUBLE,
    `bbox_max_z` DOUBLE,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_building_deleted (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 只保留仓库，建筑数据通过 init-db.js 从数字孪生项目导入
INSERT INTO `building` (`id`, `name`, `latitude`, `longitude`, `x`, `y`, `z`, `height`, `type`, `color`, `is_warehouse`, `is_landmark`, `bbox_min_x`, `bbox_min_y`, `bbox_min_z`, `bbox_max_x`, `bbox_max_y`, `bbox_max_z`, `deleted`) VALUES
(1, 'CBD配送中心', 39.9085, 116.4530, -200.0, -500.0, 75.0, 30, 'warehouse', '#ef4444', 1, 0, -250, -550, 0, -150, -450, 30, 0);

CREATE TABLE IF NOT EXISTS `delivery_resource` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `type` VARCHAR(50),
    `status` VARCHAR(50) DEFAULT 'IDLE',
    `x` DOUBLE DEFAULT 0,
    `y` DOUBLE DEFAULT 0,
    `z` DOUBLE DEFAULT 0,
    `speed` DOUBLE DEFAULT 1,
    `battery` INT DEFAULT 100,
    `current_order_id` BIGINT,
    `warehouse_id` BIGINT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_resource_deleted (`deleted`),
    INDEX idx_resource_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `delivery_resource` (`name`, `type`, `status`, `x`, `y`, `z`, `speed`, `warehouse_id`, `deleted`) VALUES
('AGV-001', 'ROBOT', 'IDLE', -200, -500, 0, 10.0, 1, 0),
('AGV-002', 'ROBOT', 'IDLE', -200, -500, 0, 10.0, 1, 0),
('AGV-003', 'ROBOT', 'IDLE', -200, -500, 0, 10.0, 1, 0),
('UAV-001', 'DRONE', 'IDLE', -200, -500, 50, 30.0, 1, 0),
('UAV-002', 'DRONE', 'IDLE', -200, -500, 50, 30.0, 1, 0);

CREATE TABLE IF NOT EXISTS `delivery_order` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no` VARCHAR(50) NOT NULL UNIQUE,
    `status` VARCHAR(50) DEFAULT 'pending',
    `source_building_id` BIGINT,
    `target_building_id` BIGINT,
    `warehouse_id` BIGINT,
    `resource_id` BIGINT,
    `delivery_type` VARCHAR(50) DEFAULT 'ground',
    `estimated_time` INT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_order_deleted (`deleted`),
    INDEX idx_order_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `delivery_order` (`order_no`, `status`, `source_building_id`, `target_building_id`, `warehouse_id`, `resource_id`, `delivery_type`, `estimated_time`, `deleted`) VALUES
('ORD202401001', 'COMPLETED', 1, 2, 1, 1, 'AGV', 15, 0),
('ORD202401002', 'DELIVERING', 1, 3, 1, 3, 'AGV', 20, 0),
('ORD202401003', 'PENDING', 1, 4, 1, NULL, 'AGV', 18, 0),
('ORD202401004', 'DELIVERING', 1, 5, 1, 5, 'UAV', 8, 0),
('ORD202401005', 'PENDING', 1, 6, 1, NULL, 'AGV', 22, 0);

CREATE TABLE IF NOT EXISTS `road_node` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `node_id` BIGINT,
    `x` DOUBLE,
    `y` DOUBLE,
    `z` DOUBLE,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_node_deleted (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `road_node` (`node_id`, `x`, `y`, `z`, `deleted`) VALUES
(1, -200, -500, 0, 0),
(2, -200, -1000, 0, 0),
(3, 0, -1000, 0, 0),
(4, 0, -500, 0, 0),
(5, 0, 0, 0, 0),
(6, 500, -1000, 0, 0),
(7, 500, -500, 0, 0),
(8, 500, 0, 0, 0),
(9, -500, -1000, 0, 0),
(10, -500, -500, 0, 0),
(11, -500, 0, 0, 0),
(12, -1000, -1000, 0, 0),
(13, -1000, -500, 0, 0),
(14, 1000, -1000, 0, 0),
(15, 1000, -500, 0, 0),
(16, 1000, 0, 0, 0);

CREATE TABLE IF NOT EXISTS `road_edge` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `from_node` BIGINT,
    `to_node` BIGINT,
    `weight` DOUBLE,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_edge_deleted (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `road_edge` (`from_node`, `to_node`, `weight`, `deleted`) VALUES
(1, 2, 500, 0),
(2, 3, 200, 0),
(3, 4, 500, 0),
(4, 5, 500, 0),
(3, 6, 500, 0),
(6, 7, 500, 0),
(7, 8, 500, 0),
(2, 9, 300, 0),
(9, 10, 500, 0),
(10, 11, 500, 0),
(9, 12, 500, 0),
(12, 13, 500, 0),
(6, 14, 500, 0),
(14, 15, 500, 0),
(15, 16, 500, 0),
(1, 10, 300, 0),
(4, 7, 500, 0),
(5, 8, 500, 0),
(10, 4, 500, 0),
(11, 5, 500, 0);
