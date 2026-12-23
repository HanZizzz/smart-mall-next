package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.CouponConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(
		name = "user_coupon",
		indexes = {
				@Index(name = "idx_user_coupon_user_status", columnList = "user_id, status"),
				@Index(name = "idx_user_coupon_coupon", columnList = "coupon_id")
		}
)
@NoArgsConstructor
@AllArgsConstructor
public class UserCoupon {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "coupon_id", nullable = false)
	private Long couponId;

	@Column(nullable = false)
	private Byte status = CouponConstant.UserCouponStatus.UNUSED;

	@Column(name = "order_no", length = 32)
	private String orderNo;

	@Column(name = "receive_time")
	private LocalDateTime receiveTime;

	@Column(name = "use_time")
	private LocalDateTime useTime;

	@PrePersist
	public void prePersist() {
		if (this.receiveTime == null) {
			this.receiveTime = LocalDateTime.now();
		}
	}
}
