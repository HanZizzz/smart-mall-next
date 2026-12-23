package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: ProductModifyDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/2/10 19:07
 * @Description: 商品修改DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductModifyDTO {
	/** 商品ID（必传） */
	@NotNull(message = ValidationMessages.ID_REQUIRED)
	private Long id;
	/** 商品名称（选传，非空则更新） */
	private String name;
	/** SPU编码（选传，非空则更新） */
	private String spuCode;
	/** 商品描述（选传） */
	private String description;
	/** 售价（选传） */
	private BigDecimal price;
	/** 原价（选传） */
	private BigDecimal originalPrice;
	/** 库存（选传） */
	private Integer stock;
	/** 分类ID（选传） */
	private Long categoryId;
	/** 品牌（选传） */
	private Long brandId;
	private String brand;
	/** 主图（选传，有文件则更新） */
	private MultipartFile mainImage;
	/** 多图（选传，有文件则更新） */
	private List<MultipartFile> images;
	/** 主视频 URL（选传） */
	private String videoUrl;
	/** 商品状态（选传：1-上架，0-下架） */
	private Integer status;
}
