package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.CouponConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "coupon")
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "coupon_code", nullable = false, length = 32)
	private String couponCode;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(name = "coupon_type", nullable = false)
	private Byte couponType = CouponConstant.Type.FULL_REDUCTION;

	@Column(name = "discount_amount", precision = 10, scale = 2)
	private BigDecimal discountAmount;

	@Column(name = "discount_rate", precision = 5, scale = 4)
	private BigDecimal discountRate;

	@Column(name = "min_amount", nullable = false, precision = 10, scale = 2)
	private BigDecimal minAmount = BigDecimal.ZERO;

	@Column(name = "total_count", nullable = false)
	private Integer totalCount = 0;

	@Column(name = "received_count", nullable = false)
	private Integer receivedCount = 0;

	@Column(name = "per_user_limit", nullable = false)
	private Integer perUserLimit = 1;

	@Column(name = "start_time", nullable = false)
	private LocalDateTime startTime;

	@Column(name = "end_time", nullable = false)
	private LocalDateTime endTime;

	@Column(nullable = false)
	private Byte status = CouponConstant.Status.ENABLED;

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
