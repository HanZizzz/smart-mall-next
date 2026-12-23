-- Smart-Mall seed data (see SQL/README.md)
-- Usage: mysql -uroot -p smart_mall < SQL/data.sql
-- 前提: 已执行 schema.sql（表结构须存在）
-- 行为: 清空 smart_mall 全部业务数据后重新写入种子数据（可重复执行）
USE `smart_mall`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ==============================
-- 清空全部表数据（保留表结构）
-- ==============================
TRUNCATE TABLE `activity_group_member`;
TRUNCATE TABLE `activity_group`;
TRUNCATE TABLE `activity`;
TRUNCATE TABLE `browse_history`;
TRUNCATE TABLE `cart`;
TRUNCATE TABLE `chat_message`;
TRUNCATE TABLE `chat`;
TRUNCATE TABLE `favorite`;
TRUNCATE TABLE `item_similarity`;
TRUNCATE TABLE `order_item`;
TRUNCATE TABLE `order_info`;
TRUNCATE TABLE `payment_record`;
TRUNCATE TABLE `product_comment`;
TRUNCATE TABLE `product_management`;
TRUNCATE TABLE `product_sales`;
TRUNCATE TABLE `product_sku`;
TRUNCATE TABLE `product_tag`;
TRUNCATE TABLE `rating`;
TRUNCATE TABLE `user_coupon`;
TRUNCATE TABLE `user_address`;
TRUNCATE TABLE `user_item_interaction`;
TRUNCATE TABLE `user_profile`;
TRUNCATE TABLE `user_role`;
TRUNCATE TABLE `user_similarity`;
TRUNCATE TABLE `role_permission`;
TRUNCATE TABLE `product`;
TRUNCATE TABLE `product_categories`;
TRUNCATE TABLE `carousel`;
TRUNCATE TABLE `coupon`;
TRUNCATE TABLE `brand`;
TRUNCATE TABLE `dictionary`;
TRUNCATE TABLE `permission`;
TRUNCATE TABLE `role`;
TRUNCATE TABLE `tag_dictionary`;
TRUNCATE TABLE `user`;
-- Flyway V9 已迁移时可取消下行注释
-- TRUNCATE TABLE `recommend_exposure_log`;

SET FOREIGN_KEY_CHECKS = 1;

-- ==============================
-- 初始化字典数据 (dictionary)
-- ==============================
INSERT INTO `dictionary` (`dict_type`, `dict_code`, `dict_name`, `sort`, `status`) VALUES
-- 商品状态
('product_status', '0', '下架', 1, 1),
('product_status', '1', '上架', 2, 1),
('product_status', '2', '审核中', 3, 1),

-- 订单状态（与 OrderStatusConstant.OrderStatusEnum 一致）
('order_status', '0', '创建中', 1, 1),
('order_status', '1', '待付款', 2, 1),
('order_status', '2', '待发货', 3, 1),
('order_status', '3', '待收货', 4, 1),
('order_status', '4', '已完成', 5, 1),
('order_status', '5', '已取消', 6, 1),
('order_status', '6', '退款中', 7, 1),
('order_status', '7', '已退款', 8, 1),
('order_status', '8', '退款失败', 9, 1),

-- 支付方式
('payment_method', '0', '未选择', 1, 1),
('payment_method', '1', '支付宝', 2, 1),
('payment_method', '2', '微信支付', 3, 1),

-- 用户性别
('gender', '0', '未知', 1, 1),
('gender', '1', '男', 2, 1),
('gender', '2', '女', 3, 1),

-- 用户状态
('user_status', '0', '禁用', 1, 1),
('user_status', '1', '启用', 2, 1),

-- 商品审核结果（可选）
('audit_result', '0', '拒绝', 1, 1),
('audit_result', '1', '通过', 2, 1);


-- 系统资源请求路径参数
INSERT INTO `dictionary` (`dict_type`, `dict_code`, `dict_name`, `sort`, `status`) VALUES
-- 图标文件资源请求参数
('path_param', '0', 'http://localhost:8080/', 9, 1);


-- ==============================
-- 初始化角色数据 (role)
-- ==============================
INSERT INTO `role` (`role_name`, `role_code`, `description`, `create_time`, `update_time`) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有系统全部权限，仅限平台创始人使用', NOW(), NOW()),
('平台管理员', 'ADMIN', '管理用户、商品审核、订单、系统配置等', NOW(), NOW()),
('商家', 'MERCHANT', '可发布商品、管理库存、处理订单、查看销售数据', NOW(), NOW()),
('客服人员', 'CUSTOMER_SERVICE', '处理用户咨询、售后、退款申请', NOW(), NOW()),
('仓库管理员', 'WAREHOUSE_MANAGER', '管理商品库存、处理发货', NOW(), NOW()),
('普通用户', 'USER', '注册用户默认角色，可浏览商品、下单、评价', NOW(), NOW());

-- ==============================
-- 初始化权限数据 (permission)
-- permission_type: 1=菜单, 2=按钮/接口
-- ==============================
INSERT INTO `permission` (`permission_code`, `permission_name`, `permission_type`) VALUES

-- 用户管理
('user:view', '查看用户列表', 2),
('user:view-detail', '查看用户详情', 2),
('user:create', '创建用户', 2),
('user:update', '编辑用户', 2),
('user:delete', '删除用户', 2),
('user:reset-password', '重置密码', 2),
('user:assign-role', '分配角色', 2),

-- 角色管理
('role:view', '查看角色列表', 2),
('role:create', '创建角色', 2),
('role:update', '编辑角色', 2),
('role:delete', '删除角色', 2),
('role:assign-permission', '分配权限', 2),

-- 权限管理（通常只给超级管理员）
('permission:view', '查看权限列表', 2),
('permission:create', '创建权限', 2),
('permission:update', '编辑权限', 2),
('permission:delete', '删除权限', 2),

-- 商品管理
('product:view', '查看商品列表', 2),
('product:view-detail', '查看商品详情', 2),
('product:create', '创建商品', 2),
('product:update', '编辑商品', 2),
('product:delete', '删除商品', 2),
('product:shelf', '商品上下架', 2),
('product:audit', '审核商品', 2),

-- 订单管理
('order:view', '查看所有订单', 2),
('order:view-own', '查看自己订单', 2),
('order:view-detail', '查看订单详情', 2),
('order:update-status', '修改订单状态（发货等）', 2),
('order:refund-handle', '处理退款申请', 2),
('order:export', '导出订单', 2),

-- 商家管理（平台侧）
('merchant:view', '查看商家列表', 2),
('merchant:view-detail', '查看商家详情', 2),
('merchant:approve', '审核商家入驻', 2),
('merchant:suspend', '禁用商家', 2),

-- 商家端功能（商家自己用）
('merchant:dashboard', '商家首页仪表盘', 1),
('merchant:sales-report', '销售报表', 1),
('merchant:store-manage', '店铺设置', 2),

-- 仓库管理
('warehouse:view', '查看库存', 2),
('warehouse:inbound', '入库操作', 2),
('warehouse:outbound', '出库操作', 2),
('warehouse:inventory-adjust', '库存调整', 2),

-- 轮播图管理
('carousel:view', '查看轮播图', 2),
('carousel:create', '创建轮播图', 2),
('carousel:update', '编辑轮播图', 2),
('carousel:delete', '删除轮播图', 2),

-- 字典管理
('dictionary:view', '查看字典', 2),
('dictionary:create', '创建字典项', 2),
('dictionary:update', '编辑字典项', 2),
('dictionary:delete', '删除字典项', 2),

-- 客服会话
('chat:view', '查看客服会话', 2),
('chat:handle', '处理会话', 2),

-- 数据报表
('report:sales', '销售报表', 1),
('report:user', '用户分析', 1),
('report:product', '商品分析', 1);


-- ==============================
-- 角色-权限关联 (role_permission)
-- ==============================

-- 1. 超级管理员：拥有所有权限
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT r.id, p.id
FROM role r
CROSS JOIN permission p
WHERE r.role_code = 'SUPER_ADMIN';

-- 2. 平台管理员 (ADMIN)
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.permission_code IN (
    -- 用户管理
    'user:view', 'user:view-detail', 'user:create', 'user:update', 'user:delete', 'user:reset-password', 'user:assign-role',
    -- 角色管理
    'role:view', 'role:create', 'role:update', 'role:delete', 'role:assign-permission',
    -- 商品管理（含审核）
    'product:view', 'product:view-detail', 'product:create', 'product:update', 'product:delete', 'product:shelf', 'product:audit',
    -- 订单管理（全部）
    'order:view', 'order:view-detail', 'order:update-status', 'order:refund-handle', 'order:export',
    -- 商家管理
    'merchant:view', 'merchant:view-detail', 'merchant:approve', 'merchant:suspend',
    -- 系统管理
    'carousel:view', 'carousel:create', 'carousel:update', 'carousel:delete',
    'dictionary:view', 'dictionary:create', 'dictionary:update', 'dictionary:delete',
    -- 报表
    'report:sales', 'report:user', 'report:product'
)
WHERE r.role_code = 'ADMIN';

-- 3. 商家 (MERCHANT)
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.permission_code IN (
    'merchant:dashboard',
    'merchant:sales-report',
    'merchant:store-manage',
    -- 商品管理（仅自己的）
    'product:view', 'product:view-detail', 'product:create', 'product:update', 'product:delete', 'product:shelf',
    -- 订单管理（仅自己的）
    'order:view-own', 'order:view-detail', 'order:update-status'
)
WHERE r.role_code = 'MERCHANT';

-- 4. 客服 (CUSTOMER_SERVICE)
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.permission_code IN (
    'order:view', 'order:view-detail', 'order:refund-handle',
    'chat:view', 'chat:handle'
)
WHERE r.role_code = 'CUSTOMER_SERVICE';

-- 5. 仓库管理员 (WAREHOUSE_MANAGER)
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.permission_code IN (
    'warehouse:view', 'warehouse:inbound', 'warehouse:outbound', 'warehouse:inventory-adjust',
    'product:view'  -- 可查看商品信息
)
WHERE r.role_code = 'WAREHOUSE_MANAGER';

-- 6. 普通用户 (USER)
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT r.id, p.id
FROM role r
JOIN permission p ON p.permission_code IN (
    'order:view-own', 'order:view-detail'
    -- 注意：普通用户通常不通过后端权限控制前端菜单，而是前端路由控制
    -- 这里仅保留必要接口权限
)
WHERE r.role_code = 'USER';



-- 检测分类表
-- DESCRIBE product_categories;


-- -- 用户标签（一级）
-- INSERT INTO tag_dictionary (tag_type, tag_code, tag_name, tag_level, parent_tag_id) VALUES
-- ('user', 'user_consumption_level_high', '高消费', 1, 0),
-- ('user', 'user_consumption_level_mid', '中消费', 1, 0),
-- ('user', 'user_consumption_level_low', '低消费', 1, 0),
-- ('user', 'user_purchase_frequency_high', '高频购买', 1, 0),
-- ('user', 'user_purchase_frequency_mid', '中频购买', 1, 0),
-- ('user', 'user_purchase_frequency_low', '低频购买', 1, 0);



-- 先插入所有一级标签
INSERT INTO `tag_dictionary` (`tag_type`, `tag_code`, `tag_name`, `tag_level`, `parent_tag_id`, `status`) VALUES
-- 商品类一级标签
('item', 'item_category', '商品品类', 1, 0, 1),
('item', 'item_brand', '品牌', 1, 0, 1),
('item', 'item_price_level', '价格等级', 1, 0, 1),
('item', 'item_attr', '商品属性', 1, 0, 1),
-- 用户类一级标签
('user', 'user_demographic', '人口属性', 1, 0, 1),
('user', 'user_consumption', '消费能力', 1, 0, 1),
('user', 'user_purchase', '购买行为', 1, 0, 1),
('user', 'user_preference', '品类偏好', 1, 0, 1);

-- 查询一级标签ID并赋值给变量（替代子查询）
-- 商品类一级标签ID
SET @item_category_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'item_category');
SET @item_brand_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'item_brand');
SET @item_price_level_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'item_price_level');
SET @item_attr_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'item_attr');

-- 用户类一级标签ID（后续插入用户二级标签用）
SET @user_demographic_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'user_demographic');
SET @user_consumption_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'user_consumption');
SET @user_purchase_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'user_purchase');
SET @user_preference_id = (SELECT id FROM tag_dictionary WHERE tag_code = 'user_preference');

-- 变量插入商品类二级标签（无任何子查询）
INSERT INTO `tag_dictionary` (`tag_type`, `tag_code`, `tag_name`, `tag_level`, `parent_tag_id`, `status`) VALUES
-- 商品品类二级标签
('item', 'item_cat_electronic', '电子产品', 2, @item_category_id, 1),
('item', 'item_cat_clothing', '服饰', 2, @item_category_id, 1),
('item', 'item_cat_food', '食品', 2, @item_category_id, 1),
('item', 'item_cat_home', '家居', 2, @item_category_id, 1),
('item', 'item_cat_beauty', '美妆', 2, @item_category_id, 1),
-- 商品品牌二级标签
('item', 'item_brand_apple', '苹果', 2, @item_brand_id, 1),
('item', 'item_brand_nike', '耐克', 2, @item_brand_id, 1),
-- 价格等级二级标签
('item', 'item_price_low', '低价（<50元）', 2, @item_price_level_id, 1),
('item', 'item_price_mid', '中价（50-500元）', 2, @item_price_level_id, 1),
('item', 'item_price_high', '高价（>500元）', 2, @item_price_level_id, 1),
-- 商品属性二级标签
('item', 'item_attr_new', '新品', 2, @item_attr_id, 1),
('item', 'item_attr_hot', '热销', 2, @item_attr_id, 1);

-- 变量插入用户类二级标签
INSERT INTO `tag_dictionary` (`tag_type`, `tag_code`, `tag_name`, `tag_level`, `parent_tag_id`, `status`) VALUES
-- 人口属性二级标签
('user', 'user_gender_male', '男', 2, @user_demographic_id, 1),
('user', 'user_gender_female', '女', 2, @user_demographic_id, 1),
('user', 'user_age_18_25', '18-25岁', 2, @user_demographic_id, 1),
-- 消费能力二级标签
('user', 'user_consumption_low', '低消费（<1000/月）', 2, @user_consumption_id, 1),
('user', 'user_consumption_mid', '中消费（1000-5000）', 2, @user_consumption_id, 1),
('user', 'user_consumption_high', '高消费（>5000/月）', 2, @user_consumption_id, 1),
-- 购买频次二级标签
('user', 'user_purchase_frequency_high', '高频（>10次/月）', 2, @user_purchase_id, 1),
-- 品类偏好二级标签
('user', 'user_pref_electronic', '偏好电子产品', 2, @user_preference_id, 1);

-- ==============================
-- 演示优惠券（与前端 SAVE10 / SAVE20 对齐）
-- ==============================
INSERT INTO `coupon` (
  `coupon_code`, `name`, `coupon_type`, `discount_amount`, `discount_rate`, `min_amount`,
  `total_count`, `received_count`, `per_user_limit`, `start_time`, `end_time`, `status`
) VALUES
('SAVE10', '全场9折券', 2, NULL, 0.9000, 0.00, 0, 0, 3, '2020-01-01 00:00:00', '2030-12-31 23:59:59', 1),
('SAVE20', '全场8折券', 2, NULL, 0.8000, 0.00, 0, 0, 3, '2020-01-01 00:00:00', '2030-12-31 23:59:59', 1),
('OFF50', '满100减50', 1, 50.00, NULL, 100.00, 1000, 0, 1, '2020-01-01 00:00:00', '2030-12-31 23:59:59', 1);

-- ==============================
-- 演示品牌
-- ==============================
INSERT INTO `brand` (`brand_code`, `name`, `description`, `sort`, `status`) VALUES
('NIKE', '耐克', '运动品牌', 10, 1),
('APPLE', '苹果', '数码品牌', 20, 1),
('AUX', '奥克斯', '家电品牌', 30, 1);

-- ==============================
-- 演示营销活动（秒杀/团购 product_id 为空，上架商品后可手动绑定）
-- ==============================
INSERT INTO `activity` (
  `activity_code`, `name`, `activity_type`, `product_id`, `activity_price`, `stock_limit`,
  `min_amount`, `discount_amount`, `group_size`, `group_duration_hours`,
  `start_time`, `end_time`, `status`
) VALUES
('FLASH001', '限时秒杀示例', 1, NULL, 99.00, 100, NULL, NULL, NULL, NULL, '2020-01-01 00:00:00', '2030-12-31 23:59:59', 1),
('FULL100', '满100减10', 2, NULL, NULL, 0, 100.00, 10.00, NULL, NULL, '2020-01-01 00:00:00', '2030-12-31 23:59:59', 1),
('GROUP001', '2人团购示例', 3, NULL, 88.00, 50, NULL, NULL, 2, 24, '2020-01-01 00:00:00', '2030-12-31 23:59:59', 1);

-- ==============================
-- 示例 SKU（需已有上架商品；将下方 product_id 改为实际 ID 后执行）
-- ==============================
-- INSERT INTO `product_sku` (`product_id`, `sku_code`, `spec_json`, `price`, `stock`, `image`, `status`)
-- SELECT id, 'DEMO-RED-M', '{"颜色":"红","尺码":"M"}', price, 50, main_image, 1
-- FROM `product` WHERE `status` = 1 ORDER BY id LIMIT 1;












