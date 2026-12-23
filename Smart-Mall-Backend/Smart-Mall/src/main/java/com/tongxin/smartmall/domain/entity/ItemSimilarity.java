package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: ItemSimilarity
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:36
 * @Description: 物品相似度表
 */
@Data
@Entity
@Table(name = "item_similarity")
@NoArgsConstructor
@AllArgsConstructor
public class ItemSimilarity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "item_a_id", nullable = false)
	private Product itemA;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "item_b_id", nullable = false)
	private Product itemB;

	private BigDecimal similarityScore = BigDecimal.ZERO; // 0.0000 ～ 1.0000
	private LocalDateTime calcTime;
}
