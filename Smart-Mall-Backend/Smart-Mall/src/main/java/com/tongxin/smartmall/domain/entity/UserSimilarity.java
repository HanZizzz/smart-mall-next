package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: UserSimilarity
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:38
 * @Description: 用户相似度表
 */
@Data
@Entity
@Table(name = "user_similarity")
@NoArgsConstructor
@AllArgsConstructor
public class UserSimilarity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_a_id", nullable = false)
	private User userA;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_b_id", nullable = false)
	private User userB;

	private BigDecimal similarityScore = BigDecimal.ZERO;
	private LocalDateTime calcTime;
}
