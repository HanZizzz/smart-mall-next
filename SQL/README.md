# Smart-Mall 数据库脚本

本目录仅保留 **`schema.sql`（建表）**、**`data.sql`（基础种子数据）** 与 **`test_data.sql`（可选演示数据）** 作为统一建库入口。

详细规划：`项目规划&设计/项目规划书（三阶段）.md`

## 全新环境（推荐）

```bash
# 1. 建库 + 全量表结构（含 favorite、payment_record、coupon、product_sku 等）
mysql -uroot -p < SQL/schema.sql

# 2. 种子数据（字典、角色、标签等，无真实隐私）
mysql -uroot -p smart_mall < SQL/data.sql

# 3. 启动后端（Flyway V1–V6 对已执行 schema 的库做幂等补齐/校验）
cd Smart-Mall-Backend/Smart-Mall && mvn spring-boot:run
```

应用配置：`spring.jpa.hibernate.ddl-auto=validate`（禁止 Hibernate 改表）。表结构变更请：

1. 新增 `src/main/resources/db/migration/V{n}__*.sql`
2. 同步更新本目录 `schema.sql`（全量基线）

## 已有库升级（未重建）

仅启动应用，Flyway 将按序执行 `db/migration/V1`–`V9`：

| 版本 | 内容 |
|------|------|
| V1 | 订单状态 0–8 + 字典 |
| V2 | `product.description` → TEXT |
| V3 | 分类 `parent_id`：0 → NULL |
| V4 | 删除 `product_management` 重复唯一索引 |
| V5 | `payment_record` / `coupon` / `user_coupon` / `product_sku` |
| V6 | `brand` / `product.brand_id` / `activity` / 拼团表 / `order_info` 活动字段 |
| V8 | `chat_message.content` → TEXT（AI 长回复） |
| V9 | `recommend_exposure_log`（推荐 A/B 曝光日志，REC-04） |

## 禁止提交

- 任何含真实手机/邮箱/地址的未脱敏 mysqldump 全量备份

备份与脱敏 SOP：`scripts/db-backup-sop.md`

Windows 一键初始化（可选）：

```powershell
.\scripts\init-db.ps1 -User root -Password root
.\scripts\seed-test-data.ps1 -User root -Password root
```
