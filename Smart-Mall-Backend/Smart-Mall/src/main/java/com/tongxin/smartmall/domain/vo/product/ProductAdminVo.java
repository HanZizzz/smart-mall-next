package com.tongxin.smartmall.domain.vo.product;

import com.tongxin.smartmall.domain.entity.ProductCategories;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: ProductAdminVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.product
 * @Date: 2026/2/11 14:08
 * @Description: 商品管理员Vo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductAdminVo{
	private Long id;
	private String name;
	private String spuCode; // SPU编码
	private String description;
	private BigDecimal price;
	private BigDecimal originalPrice;
	private Integer stock;
	private String categoryName;
	private String brand;// 品牌
	private String mainImage;
	private String images;// 存储 JSON 字符串，如 ["url1","url2"]
	private String status;// 0:下架 1:上架 2:审核
	private String createByName;// 创建人
	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
