package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.ProductSkuConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "product_sku")
@NoArgsConstructor
@AllArgsConstructor
public class ProductSku {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "product_id", nullable = false)
	private Long productId;

	@Column(name = "sku_code", nullable = false, length = 50)
	private String skuCode;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "spec_json", nullable = false)
	private String specJson;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	@Column(nullable = false)
	private Integer stock = 0;

	private String image;

	@Column(nullable = false)
	private Byte status = ProductSkuConstant.ENABLED;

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
