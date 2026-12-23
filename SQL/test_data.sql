-- Smart-Mall 演示/测试数据（在 data.sql 之后执行，可重复运行）
-- Usage: mysql -uroot -p smart_mall < SQL/test_data.sql
--
-- 测试账号（密码均为 123456，BCrypt 加密）:
--   demo         普通用户 USER
--   testmerchant 商家 MERCHANT + USER
--   testadmin    管理员 ADMIN
--
-- 商品: DEMO-* 前缀，含外套/服饰/数码/家居，供商城浏览与 AI 客服「推荐外套」等场景

USE `smart_mall`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ==============================
-- 清理旧演示数据（按依赖倒序）
-- ==============================
DELETE FROM `product_sku` WHERE `sku_code` LIKE 'DEMO-%';
DELETE FROM `product_tag` WHERE `product_id` IN (SELECT `id` FROM (SELECT `id` FROM `product` WHERE `spu_code` LIKE 'DEMO-%') AS t);
DELETE FROM `product_sales` WHERE `product_id` IN (SELECT `id` FROM (SELECT `id` FROM `product` WHERE `spu_code` LIKE 'DEMO-%') AS t);
DELETE FROM `product_management` WHERE `product_id` IN (SELECT `id` FROM (SELECT `id` FROM `product` WHERE `spu_code` LIKE 'DEMO-%') AS t);
DELETE FROM `product` WHERE `spu_code` LIKE 'DEMO-%';

DELETE FROM `carousel` WHERE `title` LIKE 'DEMO-%';
DELETE FROM `user_address` WHERE `user_id` IN (SELECT `id` FROM (SELECT `id` FROM `user` WHERE `username` IN ('demo', 'testmerchant', 'testadmin')) AS t);
DELETE FROM `user_role` WHERE `user_id` IN (SELECT `id` FROM (SELECT `id` FROM `user` WHERE `username` IN ('demo', 'testmerchant', 'testadmin')) AS t);
DELETE FROM `user` WHERE `username` IN ('demo', 'testmerchant', 'testadmin');

DELETE FROM `product_categories` WHERE `name` IN ('服饰', '电子产品', '家居') AND `parent_id` IS NULL;

SET FOREIGN_KEY_CHECKS = 1;

-- 演示账号密码: 123456
SET @pwd_123456 = '$2a$10$ijUDRZmDrqOE70KEZCPl1.2m6dmNcyaGTaxqvjCaDUxahpsI0iltq';

-- ==============================
-- 商品分类
-- ==============================
INSERT INTO `product_categories` (`name`, `parent_id`, `level`, `sort`, `icon`, `status`) VALUES
('服饰', NULL, 1, 100, '', 1),
('电子产品', NULL, 1, 90, '', 1),
('家居', NULL, 1, 80, '', 1);

SET @cat_clothing = (SELECT `id` FROM `product_categories` WHERE `name` = '服饰' AND `parent_id` IS NULL LIMIT 1);
SET @cat_electronic = (SELECT `id` FROM `product_categories` WHERE `name` = '电子产品' AND `parent_id` IS NULL LIMIT 1);
SET @cat_home = (SELECT `id` FROM `product_categories` WHERE `name` = '家居' AND `parent_id` IS NULL LIMIT 1);

SET @brand_nike = (SELECT `id` FROM `brand` WHERE `brand_code` = 'NIKE' LIMIT 1);
SET @brand_apple = (SELECT `id` FROM `brand` WHERE `brand_code` = 'APPLE' LIMIT 1);
SET @brand_aux = (SELECT `id` FROM `brand` WHERE `brand_code` = 'AUX' LIMIT 1);

SET @tag_cat_clothing = (SELECT `id` FROM `tag_dictionary` WHERE `tag_code` = 'item_cat_clothing' LIMIT 1);
SET @tag_cat_electronic = (SELECT `id` FROM `tag_dictionary` WHERE `tag_code` = 'item_cat_electronic' LIMIT 1);
SET @tag_cat_home = (SELECT `id` FROM `tag_dictionary` WHERE `tag_code` = 'item_cat_home' LIMIT 1);
SET @tag_hot = (SELECT `id` FROM `tag_dictionary` WHERE `tag_code` = 'item_attr_hot' LIMIT 1);

-- ==============================
-- 演示商品（全部上架 status=1）
-- ==============================
INSERT INTO `product` (
  `name`, `spu_code`, `description`, `price`, `original_price`, `stock`,
  `category_id`, `brand_id`, `brand`, `main_image`, `images`, `status`, `sales_volume`
) VALUES
(
  '男士商务休闲外套',
  'DEMO-COAT-001',
  '经典剪裁商务休闲外套，适合通勤与日常穿搭，防风保暖，支持「推荐外套」客服导购测试。',
  399.00, 499.00, 120,
  @cat_clothing, @brand_nike, '耐克',
  'https://picsum.photos/seed/sm-coat-1/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-coat-1a/600/600', 'https://picsum.photos/seed/sm-coat-1b/600/600'),
  1, 256
),
(
  '轻薄防风夹克外套',
  'DEMO-COAT-002',
  '春秋季轻薄夹克，连帽设计，户外运动与休闲皆宜。',
  259.00, 329.00, 200,
  @cat_clothing, @brand_nike, '耐克',
  'https://picsum.photos/seed/sm-coat-2/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-coat-2a/600/600'),
  1, 188
),
(
  '中长款羊毛大衣',
  'DEMO-COAT-003',
  '中长款羊毛混纺大衣，简约版型，冬季保暖必备外套。',
  699.00, 899.00, 80,
  @cat_clothing, @brand_nike, '耐克',
  'https://picsum.photos/seed/sm-coat-3/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-coat-3a/600/600'),
  1, 95
),
(
  'Apple iPhone 15 128GB',
  'DEMO-PHONE-001',
  'A16 仿生芯片，4800 万像素主摄，支持 AI 客服「推荐手机/数码」测试。',
  5999.00, 6299.00, 50,
  @cat_electronic, @brand_apple, '苹果',
  'https://picsum.photos/seed/sm-phone-1/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-phone-1a/600/600'),
  1, 320
),
(
  'MacBook Air M2 13英寸',
  'DEMO-LAPTOP-001',
  'M2 芯片轻薄本，适合办公与学习，续航出色。',
  7999.00, 8499.00, 30,
  @cat_electronic, @brand_apple, '苹果',
  'https://picsum.photos/seed/sm-laptop-1/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-laptop-1a/600/600'),
  1, 142
),
(
  '无线降噪耳机 Pro',
  'DEMO-EARPHONE-001',
  '主动降噪，长续航，通勤必备数码配件。',
  899.00, 1099.00, 150,
  @cat_electronic, @brand_apple, '苹果',
  'https://picsum.photos/seed/sm-earphone-1/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-earphone-1a/600/600'),
  1, 410
),
(
  '多功能收纳整理箱套装',
  'DEMO-HOME-001',
  '可叠放收纳箱三件套，适合卧室与衣柜整理，家居类推荐测试。',
  129.00, 159.00, 300,
  @cat_home, @brand_aux, '奥克斯',
  'https://picsum.photos/seed/sm-home-1/600/600',
  JSON_ARRAY('https://picsum.photos/seed/sm-home-1a/600/600'),
  1, 520
);

SET @p_coat_1 = (SELECT `id` FROM `product` WHERE `spu_code` = 'DEMO-COAT-001' LIMIT 1);
SET @p_coat_2 = (SELECT `id` FROM `product` WHERE `spu_code` = 'DEMO-COAT-002' LIMIT 1);
SET @p_phone = (SELECT `id` FROM `product` WHERE `spu_code` = 'DEMO-PHONE-001' LIMIT 1);

-- ==============================
-- SKU（外套与手机示例）
-- ==============================
INSERT INTO `product_sku` (`product_id`, `sku_code`, `spec_json`, `price`, `stock`, `image`, `status`) VALUES
(@p_coat_1, 'DEMO-COAT-001-BK-L', '{"颜色":"黑色","尺码":"L"}', 399.00, 40, 'https://picsum.photos/seed/sm-coat-1/600/600', 1),
(@p_coat_1, 'DEMO-COAT-001-GY-M', '{"颜色":"灰色","尺码":"M"}', 399.00, 35, 'https://picsum.photos/seed/sm-coat-1/600/600', 1),
(@p_coat_2, 'DEMO-COAT-002-BL-M', '{"颜色":"蓝色","尺码":"M"}', 259.00, 60, 'https://picsum.photos/seed/sm-coat-2/600/600', 1),
(@p_phone, 'DEMO-PHONE-001-BK-128', '{"颜色":"黑色","容量":"128GB"}', 5999.00, 25, 'https://picsum.photos/seed/sm-phone-1/600/600', 1),
(@p_phone, 'DEMO-PHONE-001-WH-256', '{"颜色":"白色","容量":"256GB"}', 6799.00, 15, 'https://picsum.photos/seed/sm-phone-1/600/600', 1);

-- ==============================
-- 商品标签（推荐/画像）
-- ==============================
INSERT INTO `product_tag` (`product_id`, `tag_id`)
SELECT p.`id`, @tag_cat_clothing FROM `product` p WHERE p.`spu_code` LIKE 'DEMO-COAT-%'
UNION ALL
SELECT p.`id`, @tag_hot FROM `product` p WHERE p.`spu_code` IN ('DEMO-COAT-001', 'DEMO-PHONE-001', 'DEMO-HOME-001')
UNION ALL
SELECT p.`id`, @tag_cat_electronic FROM `product` p WHERE p.`spu_code` LIKE 'DEMO-PHONE-%' OR p.`spu_code` LIKE 'DEMO-LAPTOP-%' OR p.`spu_code` LIKE 'DEMO-EARPHONE-%'
UNION ALL
SELECT p.`id`, @tag_cat_home FROM `product` p WHERE p.`spu_code` = 'DEMO-HOME-001';

-- ==============================
-- 演示用户
-- ==============================
INSERT INTO `user` (`username`, `password`, `email`, `phone`, `nickname`, `avatar`, `gender`, `status`) VALUES
('demo', @pwd_123456, 'demo@test.local', '13800000001', '演示用户', '', 1, 1),
('testmerchant', @pwd_123456, 'merchant@test.local', '13800000002', '演示商家', '', 1, 1),
('testadmin', @pwd_123456, 'admin@test.local', '13800000003', '演示管理员', '', 1, 1);

SET @u_demo = (SELECT `id` FROM `user` WHERE `username` = 'demo' LIMIT 1);
SET @u_merchant = (SELECT `id` FROM `user` WHERE `username` = 'testmerchant' LIMIT 1);
SET @u_admin = (SELECT `id` FROM `user` WHERE `username` = 'testadmin' LIMIT 1);

SET @role_user = (SELECT `id` FROM `role` WHERE `role_code` = 'USER' LIMIT 1);
SET @role_merchant = (SELECT `id` FROM `role` WHERE `role_code` = 'MERCHANT' LIMIT 1);
SET @role_admin = (SELECT `id` FROM `role` WHERE `role_code` = 'ADMIN' LIMIT 1);

INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(@u_demo, @role_user),
(@u_merchant, @role_user),
(@u_merchant, @role_merchant),
(@u_admin, @role_admin);

INSERT INTO `user_address` (`user_id`, `recipient`, `phone`, `province`, `city`, `district`, `detail_address`, `as_default`) VALUES
(@u_demo, '张三', '13800000001', '广东省', '深圳市', '南山区', '科技园南路 88 号', 1);

-- 商家可管理全部演示商品
INSERT INTO `product_management` (`user_id`, `product_id`, `management_type`, `status`, `create_by`, `remark`)
SELECT @u_merchant, p.`id`, 1, 1, @u_admin, '演示数据自动分配'
FROM `product` p
WHERE p.`spu_code` LIKE 'DEMO-%';

-- ==============================
-- 轮播图
-- ==============================
INSERT INTO `carousel` (`title`, `image_url`, `jump_url`, `sort`, `status`, `start_time`, `end_time`, `remark`) VALUES
('DEMO-秋冬外套专场', 'https://picsum.photos/seed/sm-banner-coat/1200/400', '/shop?category=服饰', 100, 1, '2020-01-01 00:00:00', '2030-12-31 23:59:59', '演示轮播'),
('DEMO-数码新品', 'https://picsum.photos/seed/sm-banner-digital/1200/400', '/shop?category=电子产品', 90, 1, '2020-01-01 00:00:00', '2030-12-31 23:59:59', '演示轮播');

-- ==============================
-- 绑定秒杀活动到演示外套（可选）
-- ==============================
UPDATE `activity`
SET `product_id` = @p_coat_2, `activity_price` = 199.00, `stock_limit` = 50
WHERE `activity_code` = 'FLASH001';

SELECT 'test_data.sql 执行完成' AS message,
       (SELECT COUNT(*) FROM `product` WHERE `spu_code` LIKE 'DEMO-%') AS demo_products,
       (SELECT COUNT(*) FROM `user` WHERE `username` IN ('demo', 'testmerchant', 'testadmin')) AS demo_users;
