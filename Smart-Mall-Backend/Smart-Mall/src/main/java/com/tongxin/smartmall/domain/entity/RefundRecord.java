package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "refund_record")
@NoArgsConstructor
@AllArgsConstructor
public class RefundRecord {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "order_no")
	private String orderNo;

	@Column(name = "user_id")
	private Long userId;

	@Column(name = "refund_amount")
	private BigDecimal refundAmount;

	private String reason;
	private Byte status = 0;
	@Column(name = "merchant_remark")
	private String merchantRemark;

	@Column(name = "operator_id")
	private Long operatorId;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
