-- 顶级分类 parent_id: 0 -> NULL，修复自关联外键
ALTER TABLE `product_categories` DROP FOREIGN KEY `product_categories_ibfk_1`;

UPDATE `product_categories` SET `parent_id` = NULL WHERE `parent_id` = 0;

ALTER TABLE `product_categories`
  MODIFY COLUMN `parent_id` bigint NULL DEFAULT NULL COMMENT '父分类ID（NULL=顶级分类）';

ALTER TABLE `product_categories`
  ADD CONSTRAINT `product_categories_ibfk_1`
  FOREIGN KEY (`parent_id`) REFERENCES `product_categories` (`id`) ON DELETE CASCADE;
