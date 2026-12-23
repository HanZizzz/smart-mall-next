package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "seckill_order")
@NoArgsConstructor
@AllArgsConstructor
public class SeckillOrder {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "activity_id")
	private Long activityId;

	@Column(name = "order_no")
	private String orderNo;

	@Column(name = "user_id")
	private Long userId;

	private Integer quantity = 1;
	private Byte status = 0;

	@Column(name = "expire_time")
	private LocalDateTime expireTime;

	private LocalDateTime createTime;
}
