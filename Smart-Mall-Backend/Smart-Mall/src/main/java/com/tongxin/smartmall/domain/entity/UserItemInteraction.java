package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: UserItemInteraction
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:33
 * @Description: 用户交互行为表
 */
@Data
@Entity
@Table(name = "user_item_interaction")
@NoArgsConstructor
@AllArgsConstructor
public class UserItemInteraction {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	private Byte interactionType;   // 1-5
	private Byte interactionScore;  // 权重分
	private LocalDateTime interactionTime;
}


