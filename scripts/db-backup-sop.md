# 数据库备份与脱敏 SOP

## 备份（生产/预发）

```bash
mysqldump -uroot -p --single-transaction --routines --triggers smart_mall \
  | gzip | openssl enc -aes-256-cbc -salt -out smart_mall_$(date +%Y%m%d).sql.gz.enc
```

- 密钥通过环境变量或密钥管理服务注入，勿写入仓库。
- 保留周期与异地存储按运维规范执行。

## 导出前脱敏（用于开发/演示）

对以下字段做掩码或替换为虚构值后再导入非生产库：

| 表 | 字段 |
|----|------|
| `user` | `email`, `phone` |
| `user_address` | `receiver_name`, `phone`, `detail_address` |
| `order_info` | `shipping_address`, `shipping_phone`, `receiver_name` |

示例（仅演示思路，生产请在专用脚本中实现）：

```sql
UPDATE user SET phone = CONCAT('138****', RIGHT(phone, 4)) WHERE phone IS NOT NULL;
UPDATE user SET email = CONCAT('user', id, '@example.invalid') WHERE email IS NOT NULL;
```

## Git 策略

- 禁止提交任何未脱敏的全量数据库备份文件（见根目录 `.gitignore`）。
- 种子数据仅使用 `SQL/data.sql` 与 `SQL/test_data.sql` 中的虚构演示账号。
