CREATE TABLE IF NOT EXISTS `payment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付流水ID',
  `order_no` varchar(32) NOT NULL COMMENT '业务订单号',
  `user_id` bigint NULL DEFAULT NULL COMMENT '支付用户ID',
  `channel` tinyint NOT NULL DEFAULT 0 COMMENT '支付渠道（0未选 1支付宝 2微信）',
  `trade_no` varchar(64) NULL DEFAULT NULL COMMENT '第三方支付流水号',
  `amount` decimal(10, 2) NOT NULL COMMENT '支付金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待支付 1成功 2失败 3已关闭',
  `notify_time` datetime NULL DEFAULT NULL COMMENT '回调通知时间',
  `raw_notify` json NULL COMMENT '支付回调原始报文',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_trade_no` (`trade_no`),
  KEY `idx_payment_order_no` (`order_no`),
  KEY `idx_payment_user_status` (`user_id`, `status`),
  CONSTRAINT `payment_record_chk_1` CHECK (`amount` >= 0),
  CONSTRAINT `payment_record_chk_2` CHECK (`status` IN (0, 1, 2, 3))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水表';

CREATE TABLE IF NOT EXISTS `coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `coupon_code` varchar(32) NOT NULL COMMENT '券码',
  `name` varchar(100) NOT NULL COMMENT '优惠券名称',
  `coupon_type` tinyint NOT NULL DEFAULT 1 COMMENT '1满减 2折扣 3无门槛',
  `discount_amount` decimal(10, 2) NULL DEFAULT NULL,
  `discount_rate` decimal(5, 4) NULL DEFAULT NULL,
  `min_amount` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `total_count` int NOT NULL DEFAULT 0,
  `received_count` int NOT NULL DEFAULT 0,
  `per_user_limit` int NOT NULL DEFAULT 1,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_coupon_code` (`coupon_code`),
  KEY `idx_coupon_status_time` (`status`, `start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户券ID',
  `user_id` bigint NOT NULL,
  `coupon_id` bigint NOT NULL,
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
  `order_no` varchar(32) NULL DEFAULT NULL,
  `receive_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `use_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_coupon_user_status` (`user_id`, `status`),
  KEY `idx_user_coupon_coupon` (`coupon_id`),
  CONSTRAINT `user_coupon_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_coupon_ibfk_2` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_coupon_chk_1` CHECK (`status` IN (0, 1, 2))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

CREATE TABLE IF NOT EXISTS `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `product_id` bigint NOT NULL,
  `sku_code` varchar(50) NOT NULL,
  `spec_json` json NOT NULL,
  `price` decimal(10, 2) NOT NULL,
  `stock` int NOT NULL DEFAULT 0,
  `image` varchar(255) NULL DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sku_code` (`sku_code`),
  UNIQUE KEY `uk_product_spec` (`product_id`, `sku_code`),
  KEY `idx_sku_product_status` (`product_id`, `status`),
  CONSTRAINT `product_sku_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
  CONSTRAINT `product_sku_chk_1` CHECK (`price` >= 0),
  CONSTRAINT `product_sku_chk_2` CHECK (`stock` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SKU表';
