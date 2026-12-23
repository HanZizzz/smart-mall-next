package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: Favorite
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/4/20 16:35
 * @Description: 商品收藏表
 */
@Data
@Entity
@Table(
		name = "favorite",
		uniqueConstraints = {
				@UniqueConstraint(name = "uk_favorite_user_product", columnNames = {"user_id", "product_id"})
		},
		indexes = {
				@Index(name = "idx_favorite_user_status", columnList = "user_id,status"),
				@Index(name = "idx_favorite_product_status", columnList = "product_id,status")
		}
)
@NoArgsConstructor
@AllArgsConstructor
public class Favorite {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	private Byte status = 1; // 0:已取消 1:已收藏
	private LocalDateTime createTime;
	private LocalDateTime updateTime;

	@PrePersist
	public void prePersist() {
		this.createTime = LocalDateTime.now();
		this.updateTime = LocalDateTime.now();
	}

	@PreUpdate
	public void preUpdate() {
		this.updateTime = LocalDateTime.now();
	}
}
