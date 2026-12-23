-- REC-04：推荐曝光日志（A/B 在线评估）
CREATE TABLE IF NOT EXISTS recommend_exposure_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    variant      VARCHAR(16)  NOT NULL COMMENT 'A=对照组 B=实验组',
    algorithm    VARCHAR(32)  NOT NULL,
    product_ids  TEXT         NOT NULL COMMENT 'JSON 数组',
    created_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, created_time),
    KEY idx_variant_time (variant, created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐曝光日志';
