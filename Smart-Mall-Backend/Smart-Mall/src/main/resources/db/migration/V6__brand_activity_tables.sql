-- 品牌主数据
CREATE TABLE IF NOT EXISTS `brand` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
  `brand_code` varchar(50) NOT NULL COMMENT '品牌编码',
  `name` varchar(100) NOT NULL COMMENT '品牌名称',
  `logo` varchar(255) NULL DEFAULT NULL COMMENT '品牌Logo',
  `description` varchar(500) NULL DEFAULT NULL COMMENT '品牌描述',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_brand_code` (`brand_code`),
  UNIQUE KEY `uk_brand_name` (`name`),
  KEY `idx_brand_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌表';

-- 商品关联品牌
ALTER TABLE `product`
  ADD COLUMN `brand_id` bigint NULL DEFAULT NULL COMMENT '品牌ID' AFTER `category_id`;

ALTER TABLE `product`
  ADD KEY `idx_product_brand_id` (`brand_id`);

ALTER TABLE `product`
  ADD CONSTRAINT `product_ibfk_brand` FOREIGN KEY (`brand_id`) REFERENCES `brand` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT;

-- 从既有 product.brand 文本迁移品牌主数据
INSERT INTO `brand` (`brand_code`, `name`, `status`, `sort`)
SELECT
  CONCAT('AUTO_', SUBSTRING(REPLACE(UUID(), '-', ''), 1, 12)),
  TRIM(p.`brand`),
  1,
  0
FROM `product` p
WHERE p.`brand` IS NOT NULL AND TRIM(p.`brand`) <> ''
  AND NOT EXISTS (SELECT 1 FROM `brand` b WHERE b.`name` = TRIM(p.`brand`))
GROUP BY TRIM(p.`brand`);

UPDATE `product` p
INNER JOIN `brand` b ON TRIM(p.`brand`) = b.`name`
SET p.`brand_id` = b.`id`
WHERE p.`brand` IS NOT NULL AND TRIM(p.`brand`) <> '';

-- 营销活动
CREATE TABLE IF NOT EXISTS `activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `activity_code` varchar(32) NOT NULL COMMENT '活动编码',
  `name` varchar(100) NOT NULL COMMENT '活动名称',
  `activity_type` tinyint NOT NULL COMMENT '1秒杀 2满减 3团购',
  `product_id` bigint NULL DEFAULT NULL COMMENT '关联商品（秒杀/团购）',
  `sku_code` varchar(50) NULL DEFAULT NULL COMMENT '关联SKU编码',
  `activity_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '活动价（秒杀/团购）',
  `stock_limit` int NOT NULL DEFAULT 0 COMMENT '活动库存上限（0不限）',
  `sold_count` int NOT NULL DEFAULT 0 COMMENT '已售数量',
  `min_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '满减门槛',
  `discount_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '满减金额',
  `discount_rate` decimal(5, 4) NULL DEFAULT NULL COMMENT '满减折扣率（可选）',
  `group_size` int NULL DEFAULT NULL COMMENT '成团人数',
  `group_duration_hours` int NULL DEFAULT NULL COMMENT '拼团有效小时数',
  `rule_json` json NULL COMMENT '扩展规则',
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_code` (`activity_code`),
  KEY `idx_activity_type_status_time` (`activity_type`, `status`, `start_time`, `end_time`),
  KEY `idx_activity_product` (`product_id`, `status`),
  CONSTRAINT `activity_ibfk_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE SET NULL,
  CONSTRAINT `activity_chk_1` CHECK (`activity_type` IN (1, 2, 3)),
  CONSTRAINT `activity_chk_2` CHECK (`sold_count` >= 0),
  CONSTRAINT `activity_chk_3` CHECK ((`start_time` IS NULL) OR (`end_time` IS NULL) OR (`start_time` <= `end_time`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='营销活动表';

-- 拼团实例
CREATE TABLE IF NOT EXISTS `activity_group` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activity_id` bigint NOT NULL,
  `group_no` varchar(32) NOT NULL COMMENT '团号',
  `leader_user_id` bigint NOT NULL,
  `target_size` int NOT NULL,
  `current_size` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0拼团中 1已成团 2已失败',
  `expire_time` datetime NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_group_no` (`activity_id`, `group_no`),
  KEY `idx_activity_group_status` (`activity_id`, `status`),
  CONSTRAINT `activity_group_ibfk_1` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼团实例表';

CREATE TABLE IF NOT EXISTS `activity_group_member` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `group_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `order_no` varchar(32) NULL DEFAULT NULL,
  `join_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_user` (`group_id`, `user_id`),
  KEY `idx_group_member_order` (`order_no`),
  CONSTRAINT `activity_group_member_ibfk_1` FOREIGN KEY (`group_id`) REFERENCES `activity_group` (`id`) ON DELETE CASCADE,
  CONSTRAINT `activity_group_member_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼团成员表';

ALTER TABLE `order_info`
  ADD COLUMN `activity_id` bigint NULL DEFAULT NULL COMMENT '参与的营销活动ID' AFTER `discount_amount`,
  ADD COLUMN `activity_group_no` varchar(32) NULL DEFAULT NULL COMMENT '拼团团号' AFTER `activity_id`;
