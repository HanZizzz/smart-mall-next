package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * @Title: ProductComment
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:23
 * @Description: 商品评论表
 */
@Data
@Entity
@Table(name = "product_comment")
@NoArgsConstructor
@AllArgsConstructor
public class ProductComment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id")
	private OrderInfo order;

	private String content;

	@JdbcTypeCode(SqlTypes.JSON)
	private String images; // JSON array

	private Byte status = 1; // 0:待审 1:显示 2:隐藏

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
