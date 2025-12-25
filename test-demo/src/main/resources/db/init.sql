-- ============================================
-- 分表插件测试项目 - 数据库初始化脚本 (MySQL 8+)
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS test_shard DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE test_shard;

-- ============================================
-- 1. 用户日志表 - 日期分表（按天分表）
-- ============================================
-- 创建主表结构（实际会路由到 user_log_20240101 等分表）
CREATE TABLE IF NOT EXISTS user_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    action_type VARCHAR(50),
    content VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建分表示例（实际使用时，分表会根据日期自动创建）
-- 2024年1月1日的分表
CREATE TABLE IF NOT EXISTS user_log_20240101 (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    action_type VARCHAR(50),
    content VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2024年1月2日的分表
CREATE TABLE IF NOT EXISTS user_log_20240102 (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    action_type VARCHAR(50),
    content VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- 2. 订单表 - 日期分表（按月分表）
-- ============================================
CREATE TABLE IF NOT EXISTS `order` (
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10, 2),
    status VARCHAR(20),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建分表示例（按月分表）
CREATE TABLE IF NOT EXISTS order_202401 (
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10, 2),
    status VARCHAR(20),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS order_202402 (
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10, 2),
    status VARCHAR(20),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- 3. 订单详情表 - 自定义分表（按区域分表）
-- ============================================
CREATE TABLE IF NOT EXISTS order_detail (
    detail_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    region_id VARCHAR(50) NOT NULL,
    product_id BIGINT,
    product_name VARCHAR(200),
    quantity INT,
    price DECIMAL(10, 2),
    subtotal DECIMAL(10, 2),
    INDEX idx_order_id (order_id),
    INDEX idx_region_id (region_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建分表示例（按区域代码后4位分表）
-- 区域代码 0101
CREATE TABLE IF NOT EXISTS order_detail_0101 (
    detail_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    region_id VARCHAR(50) NOT NULL,
    product_id BIGINT,
    product_name VARCHAR(200),
    quantity INT,
    price DECIMAL(10, 2),
    subtotal DECIMAL(10, 2),
    INDEX idx_order_id (order_id),
    INDEX idx_region_id (region_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 区域代码 0102
CREATE TABLE IF NOT EXISTS order_detail_0102 (
    detail_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    region_id VARCHAR(50) NOT NULL,
    product_id BIGINT,
    product_name VARCHAR(200),
    quantity INT,
    price DECIMAL(10, 2),
    subtotal DECIMAL(10, 2),
    INDEX idx_order_id (order_id),
    INDEX idx_region_id (region_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 区域代码 0103
CREATE TABLE IF NOT EXISTS order_detail_0103 (
    detail_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    region_id VARCHAR(50) NOT NULL,
    product_id BIGINT,
    product_name VARCHAR(200),
    quantity INT,
    price DECIMAL(10, 2),
    subtotal DECIMAL(10, 2),
    INDEX idx_order_id (order_id),
    INDEX idx_region_id (region_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 可以继续创建更多分表：order_detail_0104 到 order_detail_0110
CREATE TABLE IF NOT EXISTS order_detail_0104 LIKE order_detail_0101;
CREATE TABLE IF NOT EXISTS order_detail_0105 LIKE order_detail_0101;
CREATE TABLE IF NOT EXISTS order_detail_0106 LIKE order_detail_0101;
CREATE TABLE IF NOT EXISTS order_detail_0107 LIKE order_detail_0101;
CREATE TABLE IF NOT EXISTS order_detail_0108 LIKE order_detail_0101;
CREATE TABLE IF NOT EXISTS order_detail_0109 LIKE order_detail_0101;
CREATE TABLE IF NOT EXISTS order_detail_0110 LIKE order_detail_0101;

-- ============================================
-- 4. 设备表 - 自定义分表（支持多个分片字段）
-- ============================================
CREATE TABLE IF NOT EXISTS equipment (
    equipment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(200),
    segm_id VARCHAR(50),
    old_id_eqp VARCHAR(50),
    region_id VARCHAR(50),
    status VARCHAR(20),
    INDEX idx_region_id (region_id),
    INDEX idx_segm_id (segm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建分表示例（按区域代码分表）
CREATE TABLE IF NOT EXISTS equipment_3301 (
    equipment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(200),
    segm_id VARCHAR(50),
    old_id_eqp VARCHAR(50),
    region_id VARCHAR(50),
    status VARCHAR(20),
    INDEX idx_region_id (region_id),
    INDEX idx_segm_id (segm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS equipment_3302 (
    equipment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(200),
    segm_id VARCHAR(50),
    old_id_eqp VARCHAR(50),
    region_id VARCHAR(50),
    status VARCHAR(20),
    INDEX idx_region_id (region_id),
    INDEX idx_segm_id (segm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 可以继续创建更多分表：equipment_3303 到 equipment_3311
CREATE TABLE IF NOT EXISTS equipment_3303 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3304 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3305 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3306 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3307 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3308 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3309 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3310 LIKE equipment_3301;
CREATE TABLE IF NOT EXISTS equipment_3311 LIKE equipment_3301;

-- ============================================
-- 测试数据（可选）
-- ============================================
-- 注意：实际插入数据时，分表插件会自动路由到对应的分表
-- 这里只是示例，实际使用时不需要手动插入到分表
