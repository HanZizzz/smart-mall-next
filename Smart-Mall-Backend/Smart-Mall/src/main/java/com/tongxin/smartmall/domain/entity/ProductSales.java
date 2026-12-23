package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: ProductSales
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:24
 * @Description: 销量数据表
 */
@Data
@Entity
@Table(name = "product_sales")
@NoArgsConstructor
@AllArgsConstructor
public class ProductSales {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id")
	private OrderInfo order;

	private Integer quantity;
	private LocalDateTime saleTime;
	private Byte source = 1; // 1:普通 2:活动 3:秒杀
}
