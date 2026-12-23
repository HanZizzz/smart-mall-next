package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.ActivityConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "activity")
@NoArgsConstructor
@AllArgsConstructor
public class Activity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "activity_code", nullable = false, length = 32)
	private String activityCode;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(name = "activity_type", nullable = false)
	private Byte activityType;

	@Column(name = "product_id")
	private Long productId;

	@Column(name = "sku_code", length = 50)
	private String skuCode;

	@Column(name = "activity_price", precision = 10, scale = 2)
	private BigDecimal activityPrice;

	@Column(name = "stock_limit", nullable = false)
	private Integer stockLimit = 0;

	@Column(name = "sold_count", nullable = false)
	private Integer soldCount = 0;

	@Column(name = "min_amount", precision = 10, scale = 2)
	private BigDecimal minAmount;

	@Column(name = "discount_amount", precision = 10, scale = 2)
	private BigDecimal discountAmount;

	@Column(name = "discount_rate", precision = 5, scale = 4)
	private BigDecimal discountRate;

	@Column(name = "group_size")
	private Integer groupSize;

	@Column(name = "group_duration_hours")
	private Integer groupDurationHours;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "rule_json")
	private String ruleJson;

	@Column(name = "start_time", nullable = false)
	private LocalDateTime startTime;

	@Column(name = "end_time", nullable = false)
	private LocalDateTime endTime;

	@Column(nullable = false)
	private Byte status = ActivityConstant.STATUS_ENABLED;

	@Column(name = "create_time")
	private LocalDateTime createTime;

	@Column(name = "update_time")
	private LocalDateTime updateTime;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		this.createTime = now;
		this.updateTime = now;
	}

	@PreUpdate
	public void preUpdate() {
		this.updateTime = LocalDateTime.now();
	}
}
