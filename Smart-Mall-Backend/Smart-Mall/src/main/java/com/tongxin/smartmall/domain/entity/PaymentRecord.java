package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.PaymentConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付流水表（模拟/真实支付均落库）
 */
@Data
@Entity
@Table(
		name = "payment_record",
		indexes = {
				@Index(name = "idx_payment_order_no", columnList = "order_no"),
				@Index(name = "idx_payment_user_status", columnList = "user_id, status")
		}
)
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "order_no", nullable = false, length = 32)
	private String orderNo;

	@Column(name = "user_id")
	private Long userId;

	@Column(nullable = false)
	private Byte channel = PaymentConstant.Channel.NONE;

	@Column(name = "trade_no", length = 64)
	private String tradeNo;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal amount;

	@Column(nullable = false)
	private Byte status = PaymentConstant.RecordStatus.PENDING;

	@Column(name = "notify_time")
	private LocalDateTime notifyTime;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "raw_notify")
	private String rawNotify;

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
