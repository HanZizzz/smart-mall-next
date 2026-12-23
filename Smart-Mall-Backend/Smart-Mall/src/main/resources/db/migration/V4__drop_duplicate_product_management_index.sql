-- Hibernate 曾生成重复唯一索引，保留 uk_user_product
SET @idx_exists := (
  SELECT COUNT(1) FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'product_management'
    AND index_name = 'UKmiwrntqlg9v3j1bv2fw6cfq9t'
);
SET @sql := IF(@idx_exists > 0,
  'ALTER TABLE `product_management` DROP INDEX `UKmiwrntqlg9v3j1bv2fw6cfq9t`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
