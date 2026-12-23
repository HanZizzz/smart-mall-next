/*
 Navicat Premium Data Transfer

 Source Server         : SmartMallLocal
 Source Server Type    : MySQL
 Source Server Version : 80031
 Source Host           : localhost:3306
 Source Schema         : smart_mall

 Target Server Type    : MySQL
 Target Server Version : 80031
 File Encoding         : 65001

 Date: 18/04/2026 10:32:16
*/

-- Smart-Mall canonical schema (see SQL/README.md)
DROP DATABASE IF EXISTS `smart_mall`;
CREATE DATABASE IF NOT EXISTS `smart_mall` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `smart_mall`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for browse_history
-- ----------------------------
DROP TABLE IF EXISTS `browse_history`;
CREATE TABLE `browse_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '关联用户ID',
  `product_id` bigint NULL DEFAULT NULL COMMENT '关联商品ID',
  `product_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `product_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品主图（快照）',
  `view_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  `stay_time` int NULL DEFAULT 0 COMMENT '停留时间（单位：秒，预留扩展）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_browse_user_view`(`user_id` ASC, `view_time` ASC) USING BTREE COMMENT '用户浏览时间索引',
  CONSTRAINT `browse_history_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `browse_history_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '浏览历史表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for carousel
-- ----------------------------
DROP TABLE IF EXISTS `carousel`;
CREATE TABLE `carousel`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '轮播图图片URL',
  `jump_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '跳转链接（如：商品详情/活动页面）',
  `sort` int NULL DEFAULT 0 COMMENT '排序值（越大越靠前）',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:禁用 1:启用',
  `start_time` datetime NULL DEFAULT NULL COMMENT '生效开始时间（为空则立即生效）',
  `end_time` datetime NULL DEFAULT NULL COMMENT '生效结束时间（为空则永久生效）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_carousel_status_time`(`status` ASC, `start_time` ASC, `end_time` ASC) USING BTREE,
  CONSTRAINT `carousel_chk_1` CHECK ((`start_time` is null) or (`end_time` is null) or (`start_time` <= `end_time`))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '轮播图表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for cart
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `product_id` bigint NOT NULL COMMENT '关联商品ID',
  `product_sku` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `product_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `product_price` decimal(38, 2) NULL DEFAULT NULL,
  `product_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品主图（快照）',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '购买数量',
  `selected` tinyint NULL DEFAULT 1 COMMENT '0:未选中 1:已选中（下单时默认筛选选中商品）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_cart_user_product_sku`(`user_id` ASC, `product_id` ASC, `product_sku` ASC) USING BTREE COMMENT '同一用户只能添加同一商品的同一规格一次',
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_cart_user_product`(`user_id` ASC, `product_id` ASC) USING BTREE COMMENT '用户购物车商品索引',
  CONSTRAINT `cart_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `cart_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `cart_chk_1` CHECK (`quantity` > 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '购物车表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for chat
-- ----------------------------
DROP TABLE IF EXISTS `chat`;
CREATE TABLE `chat`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '对话ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '关联用户ID',
  `staff_id` bigint NULL DEFAULT NULL COMMENT '关联客服ID（人工客服时填充，AI客服为NULL）',
  `topic` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` tinyint NULL DEFAULT 1 COMMENT '0:已结束 1:进行中 2:排队中 3:转接人工 4:已关闭',
  `started_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '对话开始时间',
  `ended_time` datetime NULL DEFAULT NULL COMMENT '对话结束时间（status=0/4时自动填充）',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_chat_user_status`(`user_id` ASC, `status` ASC) USING BTREE COMMENT '用户对话状态索引',
  CONSTRAINT `chat_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `chat_chk_1` CHECK (`status` in (0,1,2,3,4))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客服对话表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `chat_id` bigint NOT NULL COMMENT '关联对话ID',
  `sender_type` tinyint NOT NULL COMMENT '0:用户 1:AI客服 2:人工客服',
  `sender_id` bigint NULL DEFAULT NULL COMMENT '发送者ID（用户ID/客服ID，AI客服填0）',
  `msg_type` tinyint NULL DEFAULT 0 COMMENT '0:文本 1:图片 2:文件',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `attachment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '附件URL（图片/文件消息必填）',
  `read_status` tinyint NULL DEFAULT 0 COMMENT '0:未读 1:已读',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `chat_id`(`chat_id` ASC) USING BTREE,
  CONSTRAINT `chat_message_ibfk_1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `chat_message_chk_1` CHECK (`sender_type` in (0,1,2)),
  CONSTRAINT `chat_message_chk_2` CHECK (`msg_type` in (0,1,2)),
  CONSTRAINT `chat_message_chk_3` CHECK ((`msg_type` in (0,1,2)) and (((`msg_type` = 0) and (`content` is not null) and (`attachment` is null)) or ((`msg_type` in (1,2)) and (`attachment` is not null) and (`content` is null))))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '对话记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for dictionary
-- ----------------------------
DROP TABLE IF EXISTS `dictionary`;
CREATE TABLE `dictionary`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典ID',
  `dict_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `dict_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `dict_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `sort` int NULL DEFAULT 0 COMMENT '排序值（越大越靠前）',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:禁用 1:启用',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_dict_type_code`(`dict_type` ASC, `dict_code` ASC) USING BTREE COMMENT '同一类型下编码唯一',
  INDEX `idx_dict_type`(`dict_type` ASC) USING BTREE COMMENT '字典类型索引',
  INDEX `idx_dict_type_status`(`dict_type` ASC, `status` ASC) USING BTREE COMMENT '字典类型状态索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for item_similarity
-- ----------------------------
DROP TABLE IF EXISTS `item_similarity`;
CREATE TABLE `item_similarity`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '相似度记录ID',
  `item_a_id` bigint NOT NULL COMMENT '商品A ID',
  `item_b_id` bigint NOT NULL COMMENT '商品B ID',
  `similarity_score` decimal(38, 2) NULL DEFAULT NULL,
  `calc_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '相似度计算时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_item_ab`(`item_a_id` ASC, `item_b_id` ASC) USING BTREE COMMENT '避免重复计算A-B和B-A',
  INDEX `item_b_id`(`item_b_id` ASC) USING BTREE,
  INDEX `idx_item_similarity`(`item_a_id` ASC, `similarity_score` ASC) USING BTREE COMMENT '按商品+相似度排序查相似商品',
  CONSTRAINT `item_similarity_ibfk_1` FOREIGN KEY (`item_a_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `item_similarity_ibfk_2` FOREIGN KEY (`item_b_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '物品相似度表（基于物品的CF）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for order_info
-- ----------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `user_id` bigint NULL DEFAULT NULL COMMENT '关联用户ID',
  `address_id` bigint NULL DEFAULT NULL COMMENT '关联用户地址ID（快照冗余，追溯用）',
  `total_amount` decimal(38, 2) NULL DEFAULT NULL,
  `actual_amount` decimal(38, 2) NULL DEFAULT NULL,
  `discount_amount` decimal(38, 2) NULL DEFAULT NULL,
  `activity_id` bigint NULL DEFAULT NULL COMMENT '参与的营销活动ID',
  `activity_group_no` varchar(32) NULL DEFAULT NULL COMMENT '拼团团号',
  `payment_method` tinyint NULL DEFAULT 0 COMMENT '支付方式（0:未选择 1:支付宝 2:微信）',
  `payment_status` tinyint NULL DEFAULT 0 COMMENT '支付状态（0:未支付 1:已支付 2:支付失败）',
  `order_status` tinyint NULL DEFAULT 0 COMMENT '订单状态（0:创建中 1:待付款 2:待发货 3:待收货 4:已完成 5:已取消 6:退款中 7:已退款 8:退款失败）',
  `shipping_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '收货地址（下单时快照，永久保留）',
  `shipping_phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `shipping_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `tracking_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '订单备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（下单时间）',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `paid_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `shipped_time` datetime NULL DEFAULT NULL COMMENT '发货时间',
  `completed_time` datetime NULL DEFAULT NULL COMMENT '完成时间（确认收货时间）',
  `cancel_time` datetime NULL DEFAULT NULL COMMENT '取消时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `address_id`(`address_id` ASC) USING BTREE,
  INDEX `idx_order_user_status_create`(`user_id` ASC, `order_status` ASC, `create_time` ASC) USING BTREE COMMENT '用户订单状态时间索引',
  INDEX `idx_order_status_create`(`order_status` ASC, `create_time` ASC) USING BTREE COMMENT '订单状态创建时间索引',
  INDEX `idx_order_tracking`(`tracking_no` ASC) USING BTREE COMMENT '物流单号索引',
  INDEX `idx_order_paid_time`(`paid_time` ASC) USING BTREE COMMENT '支付时间索引',
  INDEX `idx_order_payment_status_paid`(`payment_status` ASC, `paid_time` ASC) USING BTREE COMMENT '支付状态支付时间索引',
  CONSTRAINT `order_info_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `order_info_ibfk_2` FOREIGN KEY (`address_id`) REFERENCES `user_address` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `order_info_chk_1` CHECK (`total_amount` >= 0),
  CONSTRAINT `order_info_chk_2` CHECK (`actual_amount` >= 0),
  CONSTRAINT `order_info_chk_3` CHECK (`payment_method` in (0,1,2)),
  CONSTRAINT `order_info_chk_4` CHECK (`payment_status` in (0,1,2)),
  CONSTRAINT `order_info_chk_5` CHECK (`order_status` in (0,1,2,3,4,5,6,7,8))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for order_item
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单详情ID',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `product_id` bigint NULL DEFAULT NULL COMMENT '关联商品ID',
  `product_sku` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `product_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `product_price` decimal(38, 2) NULL DEFAULT NULL,
  `quantity` int NOT NULL COMMENT '购买数量',
  `subtotal` decimal(38, 2) NULL DEFAULT NULL,
  `product_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品主图（下单时快照）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_order_item_order`(`order_id` ASC) USING BTREE COMMENT '订单详情订单ID索引',
  CONSTRAINT `order_item_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `order_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `order_item_chk_1` CHECK (`product_price` >= 0),
  CONSTRAINT `order_item_chk_2` CHECK (`quantity` > 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单详情表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限 ID',
  `permission_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_type` tinyint NULL DEFAULT 1 COMMENT '1:菜单 2:按钮',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `permission_code`(`permission_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for brand
-- ----------------------------
DROP TABLE IF EXISTS `activity_group_member`;
DROP TABLE IF EXISTS `activity_group`;
DROP TABLE IF EXISTS `activity`;
DROP TABLE IF EXISTS `brand`;
CREATE TABLE `brand` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
  `brand_code` varchar(50) NOT NULL COMMENT '品牌编码',
  `name` varchar(100) NOT NULL COMMENT '品牌名称',
  `logo` varchar(255) NULL DEFAULT NULL,
  `description` varchar(500) NULL DEFAULT NULL,
  `sort` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_brand_code` (`brand_code`),
  UNIQUE KEY `uk_brand_name` (`name`),
  KEY `idx_brand_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌表';

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `spu_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `description` TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `price` decimal(38, 2) NULL DEFAULT NULL,
  `original_price` decimal(38, 2) NULL DEFAULT NULL,
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存数量',
  `category_id` bigint NOT NULL COMMENT '关联分类ID',
  `brand_id` bigint NULL DEFAULT NULL COMMENT '品牌ID',
  `brand` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `main_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主图URL',
  `images` json NULL COMMENT '多图URL（JSON数组，格式：[\"url1\",\"url2\"]）',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:下架 1:上架 2:审核',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `sales_volume` bigint NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `spu_code`(`spu_code` ASC) USING BTREE,
  INDEX `idx_product_category_status`(`category_id` ASC, `status` ASC) USING BTREE COMMENT '商品分类状态索引',
  INDEX `idx_product_brand_id`(`brand_id` ASC) USING BTREE,
  INDEX `idx_product_status`(`status` ASC) USING BTREE COMMENT '商品状态索引',
  FULLTEXT INDEX `ft_product_name`(`name`) WITH PARSER `ngram`,
  CONSTRAINT `product_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `product_categories` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `product_ibfk_brand` FOREIGN KEY (`brand_id`) REFERENCES `brand` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `product_chk_1` CHECK (`price` >= 0),
  CONSTRAINT `product_chk_2` CHECK (`stock` >= 0)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for product_categories
-- ----------------------------
DROP TABLE IF EXISTS `product_categories`;
CREATE TABLE `product_categories`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父分类ID（NULL=顶级分类）',
  `level` tinyint NULL DEFAULT 1 COMMENT '分类级别（1=顶级，2=二级，3=三级）',
  `sort` int NULL DEFAULT 0 COMMENT '排序值（越大越靠前）',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '分类图标URL',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:禁用 1:启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_category_name`(`parent_id` ASC, `name` ASC) USING BTREE COMMENT '同一父分类下名称唯一',
  CONSTRAINT `product_categories_ibfk_1` FOREIGN KEY (`parent_id`) REFERENCES `product_categories` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for product_comment
-- ----------------------------
DROP TABLE IF EXISTS `product_comment`;
CREATE TABLE `product_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `product_id` bigint NOT NULL COMMENT '关联商品ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '评论用户ID',
  `order_id` bigint NULL DEFAULT NULL COMMENT '关联订单ID（仅购买过商品的用户可评论）',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `images` json NULL COMMENT '多图URL（JSON数组，格式：[\"url1\",\"url2\"]）',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:待审核 1:已显示 2:已隐藏',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_comment_user_product_order`(`user_id` ASC, `product_id` ASC, `order_id` ASC) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  CONSTRAINT `product_comment_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `product_comment_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `product_comment_ibfk_3` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品评论表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for product_management
-- ----------------------------
DROP TABLE IF EXISTS `product_management`;
CREATE TABLE `product_management`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID（谁可以管理）',
  `product_id` bigint NOT NULL COMMENT '关联商品ID（管理哪个商品）',
  `management_type` tinyint NOT NULL DEFAULT 1,
  `status` tinyint NOT NULL DEFAULT 1,
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人ID（预留，记录谁分配的权限）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '权限创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '权限更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '备注（如：临时分配、运营专属）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_product`(`user_id` ASC, `product_id` ASC) USING BTREE,
  INDEX `idx_management_user_status`(`user_id` ASC, `status` ASC) USING BTREE COMMENT '按用户+状态查可管理的商品',
  INDEX `idx_management_product_status`(`product_id` ASC, `status` ASC) USING BTREE COMMENT '按商品+状态查可管理的用户',
  INDEX `idx_management_type_status`(`management_type` ASC, `status` ASC) USING BTREE COMMENT '按权限类型+状态筛选',
  CONSTRAINT `product_management_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `product_management_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品管理权限表（指定用户管理指定商品）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for product_sales
-- ----------------------------
DROP TABLE IF EXISTS `product_sales`;
CREATE TABLE `product_sales`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '销量记录ID',
  `product_id` bigint NOT NULL COMMENT '关联商品ID',
  `order_id` bigint NULL DEFAULT NULL COMMENT '关联订单ID',
  `quantity` int NOT NULL COMMENT '销量数量（本次订单购买的该商品数量）',
  `sale_time` datetime NULL DEFAULT NULL COMMENT '销售时间（与订单支付时间一致）',
  `source` tinyint NULL DEFAULT 1 COMMENT '销量来源（1:普通订单 2:活动订单 3:秒杀订单）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_sales_product_sale`(`product_id` ASC, `sale_time` ASC) USING BTREE COMMENT '商品销量时间索引',
  INDEX `idx_sales_sale_time`(`sale_time` ASC) USING BTREE COMMENT '销量时间索引',
  CONSTRAINT `product_sales_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `product_sales_ibfk_2` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销量数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for product_tag
-- ----------------------------
DROP TABLE IF EXISTS `product_tag`;
CREATE TABLE `product_tag`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联记录ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `tag_id` bigint NOT NULL COMMENT '标签字典ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_product_tag`(`product_id` ASC, `tag_id` ASC) USING BTREE,
  INDEX `idx_product_id`(`product_id` ASC) USING BTREE COMMENT '按商品查标签',
  INDEX `idx_tag_id`(`tag_id` ASC) USING BTREE COMMENT '按标签查商品',
  CONSTRAINT `product_tag_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `product_tag_ibfk_2` FOREIGN KEY (`tag_id`) REFERENCES `tag_dictionary` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品-标签关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for rating
-- ----------------------------
DROP TABLE IF EXISTS `rating`;
CREATE TABLE `rating`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评分ID',
  `product_id` bigint NOT NULL COMMENT '关联商品ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '评分用户ID',
  `order_id` bigint NULL DEFAULT NULL COMMENT '关联订单ID（快照）',
  `quality_rating` tinyint NOT NULL COMMENT '质量评分（1-5分）',
  `logistics_rating` tinyint NOT NULL COMMENT '物流评分（1-5分）',
  `service_rating` tinyint NOT NULL COMMENT '服务评分（1-5分）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_rating_user_product_order`(`user_id` ASC, `product_id` ASC, `order_id` ASC) USING BTREE COMMENT '同一用户对同一商品的同一个订单只能评分一次',
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_rating_user_product`(`user_id` ASC, `product_id` ASC) USING BTREE COMMENT '用户商品评分索引',
  INDEX `idx_rating_product_quality`(`product_id` ASC, `quality_rating` ASC) USING BTREE COMMENT '商品质量评分索引',
  CONSTRAINT `rating_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `rating_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `rating_ibfk_3` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品评分表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色 ID（主键）',
  `role_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '角色描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `role_name`(`role_name` ASC) USING BTREE,
  UNIQUE INDEX `role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '中间表主键',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_perm`(`role_id` ASC, `permission_id` ASC) USING BTREE COMMENT '避免同一角色重复绑定同一权限',
  INDEX `permission_id`(`permission_id` ASC) USING BTREE,
  CONSTRAINT `role_permission_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `role_permission_ibfk_2` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tag_dictionary
-- ----------------------------
DROP TABLE IF EXISTS `tag_dictionary`;
CREATE TABLE `tag_dictionary`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `tag_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `tag_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `tag_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `tag_level` tinyint NULL DEFAULT 1 COMMENT '标签层级（1:一级/2:二级，如品类-子品类）',
  `parent_tag_id` bigint NULL DEFAULT 0 COMMENT '父标签ID（0=顶级标签）',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:禁用 1:启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tag_type_code`(`tag_type` ASC, `tag_code` ASC) USING BTREE COMMENT '同一类型下标签编码唯一'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '标签字典表（用户/商品标签元数据）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '加密密码',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '头像URL',
  `gender` tinyint NULL DEFAULT 0 COMMENT '0:未知 1:男 2:女',
  `birthday` date NULL DEFAULT NULL COMMENT '出生日期',
  `status` tinyint NULL DEFAULT 1 COMMENT '0:禁用 1:启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_address
-- ----------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `recipient` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `province` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `city` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `district` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `detail_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '详细地址（街道+门牌号等）',
  `as_default` tinyint NULL DEFAULT 0 COMMENT '0:非默认 1:默认',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_default`(`user_id` ASC, `as_default` ASC) USING BTREE COMMENT '优化默认地址查询',
  CONSTRAINT `user_address_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户地址表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_item_interaction
-- ----------------------------
DROP TABLE IF EXISTS `user_item_interaction`;
CREATE TABLE `user_item_interaction`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '交互记录ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `product_id` bigint NOT NULL COMMENT '关联商品ID',
  `interaction_type` tinyint NOT NULL COMMENT '交互类型（1:浏览 2:加购 3:下单 4:评分 5:评论）',
  `interaction_score` tinyint NOT NULL COMMENT '交互得分（量化行为权重：浏览=1/加购=3/下单=5/评分=评分值/评论=4）',
  `interaction_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交互发生时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_product_type`(`user_id` ASC, `product_id` ASC, `interaction_type` ASC) USING BTREE COMMENT '同一用户对同一商品的同一行为仅记录一次（更新得分）',
  INDEX `idx_user_time`(`user_id` ASC, `interaction_time` ASC) USING BTREE COMMENT '按用户+时间筛选近期行为',
  INDEX `idx_product_time`(`product_id` ASC, `interaction_time` ASC) USING BTREE COMMENT '按商品+时间筛选交互用户',
  CONSTRAINT `user_item_interaction_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_item_interaction_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户-物品交互表（协同过滤核心数据源）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_profile
-- ----------------------------
DROP TABLE IF EXISTS `user_profile`;
CREATE TABLE `user_profile`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '画像记录ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `tag_id` bigint NOT NULL COMMENT '关联标签字典ID',
  `tag_weight` decimal(38, 2) NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '标签更新时间（行为发生时更新）',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '标签过期时间（如3个月无行为则失效）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_tag`(`user_id` ASC, `tag_id` ASC) USING BTREE COMMENT '同一用户同一标签仅一条记录',
  INDEX `tag_id`(`tag_id` ASC) USING BTREE,
  INDEX `idx_user_weight`(`user_id` ASC, `tag_weight` ASC) USING BTREE COMMENT '按用户+权重查询偏好标签',
  CONSTRAINT `user_profile_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_profile_ibfk_2` FOREIGN KEY (`tag_id`) REFERENCES `tag_dictionary` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户画像标签表（存储用户标签及权重）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '中间表主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id` ASC, `role_id` ASC) USING BTREE COMMENT '避免同一用户重复绑定同一角色',
  INDEX `role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `user_role_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_role_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_similarity
-- ----------------------------
DROP TABLE IF EXISTS `user_similarity`;
CREATE TABLE `user_similarity`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '相似度记录ID',
  `user_a_id` bigint NOT NULL COMMENT '用户A ID',
  `user_b_id` bigint NOT NULL COMMENT '用户B ID',
  `similarity_score` decimal(38, 2) NULL DEFAULT NULL,
  `calc_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '相似度计算时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_ab`(`user_a_id` ASC, `user_b_id` ASC) USING BTREE COMMENT '避免重复计算A-B和B-A',
  INDEX `user_b_id`(`user_b_id` ASC) USING BTREE,
  INDEX `idx_user_similarity`(`user_a_id` ASC, `similarity_score` ASC) USING BTREE COMMENT '按用户+相似度排序查相似用户',
  CONSTRAINT `user_similarity_ibfk_1` FOREIGN KEY (`user_a_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_similarity_ibfk_2` FOREIGN KEY (`user_b_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户相似度表（基于用户的CF）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `product_id` bigint NOT NULL COMMENT '关联商品ID',
  `status` tinyint NULL DEFAULT 1 COMMENT '收藏状态（0:已取消 1:已收藏）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_favorite_user_product`(`user_id`, `product_id`) USING BTREE,
  INDEX `idx_favorite_user_status_update`(`user_id`, `status`, `update_time`) USING BTREE,
  INDEX `idx_favorite_product_status`(`product_id`, `status`) USING BTREE,
  CONSTRAINT `favorite_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `favorite_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
  CONSTRAINT `favorite_chk_1` CHECK (`status` IN (0, 1))
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品收藏表';

-- ----------------------------
-- Table structure for payment_record
-- ----------------------------
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record` (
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
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_payment_trade_no`(`trade_no`) USING BTREE,
  INDEX `idx_payment_order_no`(`order_no`) USING BTREE,
  INDEX `idx_payment_user_status`(`user_id`, `status`) USING BTREE,
  CONSTRAINT `payment_record_chk_1` CHECK (`amount` >= 0),
  CONSTRAINT `payment_record_chk_2` CHECK (`status` IN (0, 1, 2, 3))
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水表';

-- ----------------------------
-- Table structure for coupon
-- ----------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `coupon_code` varchar(32) NOT NULL COMMENT '券码（可空则仅内部ID领取）',
  `name` varchar(100) NOT NULL COMMENT '优惠券名称',
  `coupon_type` tinyint NOT NULL DEFAULT 1 COMMENT '1满减 2折扣 3无门槛',
  `discount_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '减免金额',
  `discount_rate` decimal(5, 4) NULL DEFAULT NULL COMMENT '折扣率0-1',
  `min_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '最低消费门槛',
  `total_count` int NOT NULL DEFAULT 0 COMMENT '发行总量（0不限）',
  `received_count` int NOT NULL DEFAULT 0 COMMENT '已领取数量',
  `per_user_limit` int NOT NULL DEFAULT 1 COMMENT '每人限领',
  `start_time` datetime NOT NULL COMMENT '生效开始',
  `end_time` datetime NOT NULL COMMENT '生效结束',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_coupon_code`(`coupon_code`) USING BTREE,
  INDEX `idx_coupon_status_time`(`status`, `start_time`, `end_time`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- ----------------------------
-- Table structure for user_coupon
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户券ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
  `order_no` varchar(32) NULL DEFAULT NULL COMMENT '使用订单号',
  `receive_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` datetime NULL DEFAULT NULL COMMENT '使用时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_coupon_user_status`(`user_id`, `status`) USING BTREE,
  INDEX `idx_user_coupon_coupon`(`coupon_id`) USING BTREE,
  CONSTRAINT `user_coupon_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_coupon_ibfk_2` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_coupon_chk_1` CHECK (`status` IN (0, 1, 2))
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- ----------------------------
-- Table structure for product_sku
-- ----------------------------
DROP TABLE IF EXISTS `product_sku`;
CREATE TABLE `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `product_id` bigint NOT NULL COMMENT 'SPU商品ID',
  `sku_code` varchar(50) NOT NULL COMMENT 'SKU编码',
  `spec_json` json NOT NULL COMMENT '规格JSON，如{"颜色":"红","尺码":"XL"}',
  `price` decimal(10, 2) NOT NULL COMMENT 'SKU售价',
  `stock` int NOT NULL DEFAULT 0 COMMENT 'SKU库存',
  `image` varchar(255) NULL DEFAULT NULL COMMENT 'SKU图片',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sku_code`(`sku_code`) USING BTREE,
  UNIQUE INDEX `uk_product_spec`(`product_id`, `sku_code`) USING BTREE,
  INDEX `idx_sku_product_status`(`product_id`, `status`) USING BTREE,
  CONSTRAINT `product_sku_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
  CONSTRAINT `product_sku_chk_1` CHECK (`price` >= 0),
  CONSTRAINT `product_sku_chk_2` CHECK (`stock` >= 0)
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SKU表';

-- ----------------------------
-- Table structure for activity
-- ----------------------------
DROP TABLE IF EXISTS `activity_group_member`;
DROP TABLE IF EXISTS `activity_group`;
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `activity_code` varchar(32) NOT NULL COMMENT '活动编码',
  `name` varchar(100) NOT NULL COMMENT '活动名称',
  `activity_type` tinyint NOT NULL COMMENT '1秒杀 2满减 3团购',
  `product_id` bigint NULL DEFAULT NULL,
  `sku_code` varchar(50) NULL DEFAULT NULL,
  `activity_price` decimal(10, 2) NULL DEFAULT NULL,
  `stock_limit` int NOT NULL DEFAULT 0,
  `sold_count` int NOT NULL DEFAULT 0,
  `min_amount` decimal(10, 2) NULL DEFAULT NULL,
  `discount_amount` decimal(10, 2) NULL DEFAULT NULL,
  `discount_rate` decimal(5, 4) NULL DEFAULT NULL,
  `group_size` int NULL DEFAULT NULL,
  `group_duration_hours` int NULL DEFAULT NULL,
  `rule_json` json NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_code` (`activity_code`),
  KEY `idx_activity_type_status_time` (`activity_type`, `status`, `start_time`, `end_time`),
  KEY `idx_activity_product` (`product_id`, `status`),
  CONSTRAINT `activity_ibfk_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE SET NULL,
  CONSTRAINT `activity_chk_1` CHECK (`activity_type` IN (1, 2, 3)),
  CONSTRAINT `activity_chk_2` CHECK (`sold_count` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='营销活动表';

CREATE TABLE `activity_group` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activity_id` bigint NOT NULL,
  `group_no` varchar(32) NOT NULL,
  `leader_user_id` bigint NOT NULL,
  `target_size` int NOT NULL,
  `current_size` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 0,
  `expire_time` datetime NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_group_no` (`activity_id`, `group_no`),
  CONSTRAINT `activity_group_ibfk_1` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼团实例表';

CREATE TABLE `activity_group_member` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `group_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `order_no` varchar(32) NULL DEFAULT NULL,
  `join_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_user` (`group_id`, `user_id`),
  CONSTRAINT `activity_group_member_ibfk_1` FOREIGN KEY (`group_id`) REFERENCES `activity_group` (`id`) ON DELETE CASCADE,
  CONSTRAINT `activity_group_member_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼团成员表';

-- ----------------------------
-- Triggers structure for table product
-- ----------------------------
DROP TRIGGER IF EXISTS `trg_product_images_default`;
delimiter ;;
CREATE TRIGGER `trg_product_images_default` BEFORE INSERT ON `product` FOR EACH ROW BEGIN
  IF NEW.images IS NULL THEN
    SET NEW.images = '[]';
  END IF;
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table product_comment
-- ----------------------------
DROP TRIGGER IF EXISTS `trg_comment_images_default`;
delimiter ;;
CREATE TRIGGER `trg_comment_images_default` BEFORE INSERT ON `product_comment` FOR EACH ROW BEGIN
  IF NEW.images IS NULL THEN
    SET NEW.images = '[]';
  END IF;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;

