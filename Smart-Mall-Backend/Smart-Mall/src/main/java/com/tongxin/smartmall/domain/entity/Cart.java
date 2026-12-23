package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

/**
 * @Title: Cart
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:28
 * @Description: 购物车表
 */
@Data
@Entity
@Table(name = "cart")
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	private String productSku;
	private String productName;
	private BigDecimal productPrice;
	private String productImage;
	private Integer quantity = 1;
	private Byte selected = 1; // 0:未选 1:已选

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
