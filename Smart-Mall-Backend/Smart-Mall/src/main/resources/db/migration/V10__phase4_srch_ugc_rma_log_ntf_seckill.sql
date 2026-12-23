-- Phase 4 foundation: SRCH / UGC / RMA / LOG / NTF / SECKILL / PROD-MEDIA

-- FULLTEXT index (idempotent)
SET @ft_exists := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'product' AND index_name = 'ft_product_name'
);
SET @ft_sql := IF(@ft_exists = 0,
    'ALTER TABLE product ADD FULLTEXT INDEX ft_product_name(name) WITH PARSER ngram',
    'SELECT 1');
PREPARE ft_stmt FROM @ft_sql;
EXECUTE ft_stmt;
DEALLOCATE PREPARE ft_stmt;

-- Product media (HLS / MP4)
SET @col_video := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'product' AND column_name = 'video_url'
);
SET @col_video_sql := IF(@col_video = 0,
    'ALTER TABLE product ADD COLUMN video_url varchar(512) NULL COMMENT ''主视频 URL（MP4/HLS）'' AFTER images',
    'SELECT 1');
PREPARE v_stmt FROM @col_video_sql;
EXECUTE v_stmt;
DEALLOCATE PREPARE v_stmt;

-- SRCH
CREATE TABLE IF NOT EXISTS search_query_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NULL,
    keyword VARCHAR(128) NOT NULL,
    expanded_keyword VARCHAR(256) NULL,
    result_count INT NOT NULL DEFAULT 0,
    client_ip VARCHAR(64) NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sql_keyword_time (keyword, create_time),
    KEY idx_sql_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搜索日志';

CREATE TABLE IF NOT EXISTS search_synonym (
    id BIGINT NOT NULL AUTO_INCREMENT,
    term VARCHAR(64) NOT NULL COMMENT '用户词',
    synonym VARCHAR(64) NOT NULL COMMENT '扩展词',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_synonym_pair (term, synonym),
    KEY idx_synonym_term (term, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搜索同义词';

INSERT IGNORE INTO search_synonym (term, synonym, status) VALUES
('外套', '夹克', 1),
('夹克', '外套', 1),
('手机', '智能手机', 1),
('coat', 'jacket', 1),
('jacket', 'coat', 1);

-- UGC
CREATE TABLE IF NOT EXISTS product_qa (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    question VARCHAR(512) NOT NULL,
    answer VARCHAR(1024) NULL,
    answer_user_id BIGINT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待答 1已答 2隐藏',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    answer_time DATETIME NULL,
    PRIMARY KEY (id),
    KEY idx_qa_product (product_id, status),
    CONSTRAINT fk_qa_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE,
    CONSTRAINT fk_qa_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品问答';

CREATE TABLE IF NOT EXISTS comment_helpful (
    id BIGINT NOT NULL AUTO_INCREMENT,
    comment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_helpful (comment_id, user_id),
    CONSTRAINT fk_helpful_comment FOREIGN KEY (comment_id) REFERENCES product_comment(id) ON DELETE CASCADE,
    CONSTRAINT fk_helpful_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价有用投票';

-- RMA
CREATE TABLE IF NOT EXISTS refund_record (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL,
    user_id BIGINT NOT NULL,
    refund_amount DECIMAL(10,2) NOT NULL,
    reason VARCHAR(512) NOT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1已同意 2已拒绝 3已完成',
    merchant_remark VARCHAR(512) NULL,
    operator_id BIGINT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_refund_order (order_no),
    KEY idx_refund_user (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退款流水';

-- LOG
CREATE TABLE IF NOT EXISTS logistics (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL,
    carrier_code VARCHAR(32) NOT NULL DEFAULT 'MOCK',
    carrier_name VARCHAR(64) NOT NULL DEFAULT 'Mock Express',
    tracking_no VARCHAR(64) NOT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0运输中 1已签收',
    eta_date DATE NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_logistics_order (order_no),
    KEY idx_logistics_tracking (tracking_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流主表';

CREATE TABLE IF NOT EXISTS logistics_trace (
    id BIGINT NOT NULL AUTO_INCREMENT,
    logistics_id BIGINT NOT NULL,
    trace_time DATETIME NOT NULL,
    location VARCHAR(128) NULL,
    description VARCHAR(512) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_trace_logistics (logistics_id, trace_time),
    CONSTRAINT fk_trace_logistics FOREIGN KEY (logistics_id) REFERENCES logistics(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流轨迹';

-- NTF
CREATE TABLE IF NOT EXISTS user_notification (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(1024) NOT NULL,
    type TINYINT NOT NULL DEFAULT 1 COMMENT '1订单 2营销 3系统',
    ref_no VARCHAR(64) NULL COMMENT '关联订单号等',
    read_flag TINYINT NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notify_user (user_id, read_flag, create_time),
    CONSTRAINT fk_notify_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户站内通知';

-- SECKILL reservation audit
CREATE TABLE IF NOT EXISTS seckill_order (
    id BIGINT NOT NULL AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    order_no VARCHAR(32) NOT NULL,
    user_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已取消 3已超时',
    expire_time DATETIME NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_seckill_order (order_no),
    KEY idx_seckill_activity (activity_id, status),
    KEY idx_seckill_expire (status, expire_time),
    CONSTRAINT fk_seckill_activity FOREIGN KEY (activity_id) REFERENCES activity(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀订单占位';
