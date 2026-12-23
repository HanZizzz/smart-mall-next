package com.tongxin.smartmall.domain.dto.product;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: ProductCreateDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/2/9 10:23
 * @Description: 创建商品DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateDTO {
	private String name;
	private String spuCode; // SPU编码
	private String description;
	private BigDecimal price;
	private BigDecimal originalPrice;
	private Integer stock;// 库存数量

	private Long categoryId;

	private Long brandId;
	private String brand;// 品牌名称（无 brandId 时按名称绑定）
	private MultipartFile mainImage;// 主图文件

	private List<MultipartFile> images; // 图片文件列表

	private Byte status = 1; // 0:下架 1:上架 2:审核

//	private HttpServletRequest request;
}
