package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: Product
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:18
 * @Description: 商品表
 */
@Data
@Entity
@Table(name = "product")
@NoArgsConstructor
@AllArgsConstructor
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;
	private String spuCode; // SPU编码
	@Column(columnDefinition = "TEXT")
	private String description;
	private BigDecimal price;
	private BigDecimal originalPrice;
	private Integer stock;
	private Long salesVolume; // 销量

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id", nullable = false)
	private ProductCategories category;

	@Column(name = "brand_id")
	private Long brandId;

	/** 冗余品牌名称，便于列表展示与兼容旧接口 */
	private String brand;
	private String mainImage;

	@JdbcTypeCode(SqlTypes.JSON)
	private String images; // 存储 JSON 字符串，如 ["url1","url2"]

	@Column(name = "video_url", length = 512)
	private String videoUrl;

	private Byte status = 1; // 0:下架 1:上架 2:审核
	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
