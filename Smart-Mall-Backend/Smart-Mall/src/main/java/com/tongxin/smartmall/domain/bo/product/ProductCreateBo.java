package com.tongxin.smartmall.domain.bo.product;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: ProductCreateBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/2/9 10:43
 * @Description: 创建商品业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateBo {
	private String name;
	private String spuCode; // SPU编码
	private String description;
	private BigDecimal price;
	private BigDecimal originalPrice;
	private Integer stock;// 库存数量

	private Long categoryId;// 商品分类id

	private Long brandId;
	private String brand;// 品牌名称（无 brandId 时按名称绑定/自动建品牌）

	private MultipartFile mainImage;// 主图文件
	private String mainImageUrl;// 主图url

	private List<MultipartFile> images; // 图片文件列表
	private String imagesUrl; // 存储 JSON 字符串，如 ["url1","url2"]

	private Byte status = 1; // 0:下架 1:上架 2:审核
	private Long createBy; //创建人id

	private String ip;
	private HttpServletRequest request;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
