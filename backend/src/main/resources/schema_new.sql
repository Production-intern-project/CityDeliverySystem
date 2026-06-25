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

INSERT INTO `building` (`name`, `x`, `y`, `z`, `height`, `type`, `color`, `is_warehouse`, `is_landmark`, `deleted`) VALUES
('配送中心A', 0, 0, 0, 20, 'warehouse', '#c06a4a', 1, 0, 0),
('教学楼1', 15, 10, 0, 30, 'educational', '#4a7bc0', 0, 0, 0),
('教学楼2', 15, -10, 0, 25, 'educational', '#4a7bc0', 0, 0, 0),
('宿舍楼1', -15, 10, 0, 18, 'residential', '#4ac08a', 0, 0, 0),
('宿舍楼2', -15, -10, 0, 22, 'residential', '#4ac08a', 0, 0, 0),
('图书馆', 0, 20, 0, 15, 'landmark', '#c04a7b', 0, 1, 0),
('体育馆', 0, -20, 0, 12, 'landmark', '#7bc04a', 0, 1, 0),
('食堂', 10, 0, 0, 8, 'facility', '#c0a44a', 0, 0, 0);

CREATE TABLE IF NOT EXISTS `delivery_resource` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `type` VARCHAR(50),
    `status` VARCHAR(50) DEFAULT 'available',
    `x` DOUBLE DEFAULT 0,
    `y` DOUBLE DEFAULT 0,
    `z` DOUBLE DEFAULT 0,
    `speed` DOUBLE DEFAULT 1,
    `current_order_id` BIGINT,
    `warehouse_id` BIGINT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_resource_deleted (`deleted`),
    INDEX idx_resource_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `delivery_resource` (`name`, `type`, `status`, `x`, `y`, `z`, `speed`, `warehouse_id`, `deleted`) VALUES
('配送车001', 'vehicle', 'available', 0, 0, 0, 2.5, 1, 0),
('配送车002', 'vehicle', 'available', 0, 0, 0, 2.5, 1, 0),
('配送车003', 'vehicle', 'working', 5, 5, 0, 2.5, 1, 0),
('无人机001', 'drone', 'available', 0, 0, 0, 5, 1, 0),
('无人机002', 'drone', 'working', 10, 0, 5, 5, 1, 0);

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
('ORD202401001', 'completed', 1, 4, 1, 1, 'ground', 15, 0),
('ORD202401002', 'delivering', 1, 5, 1, 3, 'ground', 20, 0),
('ORD202401003', 'pending', 1, 2, 1, NULL, 'ground', 18, 0),
('ORD202401004', 'delivering', 1, 6, 1, 5, 'air', 8, 0),
('ORD202401005', 'pending', 1, 3, 1, NULL, 'ground', 22, 0);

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
(1, 0, 0, 0, 0),
(2, 10, 0, 0, 0),
(3, 15, 10, 0, 0),
(4, 15, -10, 0, 0),
(5, -10, 0, 0, 0),
(6, -15, 10, 0, 0),
(7, -15, -10, 0, 0),
(8, 0, 20, 0, 0),
(9, 0, -20, 0, 0),
(10, 10, 0, 0, 0);

CREATE TABLE IF NOT EXISTS `road_edge` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `from_node` BIGINT,
    `to_node` BIGINT,
    `weight` DOUBLE,
    `deleted` TINYINT(1) DEFAULT 0,
    INDEX idx_edge_deleted (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `road_edge` (`from_node`, `to_node`, `weight`, `deleted`) VALUES
(1, 2, 10, 0),
(2, 3, 10, 0),
(2, 4, 10, 0),
(1, 5, 10, 0),
(5, 6, 10, 0),
(5, 7, 10, 0),
(1, 8, 20, 0),
(1, 9, 20, 0),
(2, 10, 5, 0),
(10, 1, 10, 0);