package com.tongxin.smartmall.domain.bo.product;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: ProductModifyBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/2/10 19:20
 * @Description: 商品修改业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductModifyBo {
	/** 商品ID（必传） */
	@NotNull(message = ValidationMessages.ID_REQUIRED)
	@NotBlank(message = ValidationMessages.ID_REQUIRED)
	private Long id;
	/** 商品名称（选传） */
	private String name;
	/** SPU编码（选传） */
	private String spuCode;
	/** 商品描述（选传） */
	private String description;
	/** 售价（选传） */
	private BigDecimal price;
	/** 原价（选传） */
	private BigDecimal originalPrice;
	/** 库存（选传） */
	private Integer stock;
	/** 销量（只读，不参与修改） */
	private Long salesVolume;
	/** 分类ID（选传） */
	private Long categoryId;
	/** 品牌（选传） */
	private Long brandId;
	private String brand;
	/** 主图URL（由文件上传后赋值） */
	private String mainImageUrl;
	/** 多图URL列表（JSON字符串，由文件上传后赋值） */
	private String imagesUrl;
	/** 主视频 URL（MP4/HLS） */
	private String videoUrl;
	/** 商品状态（选传） */
	private Integer status;
	/** 当前登录用户ID（由Token解析后赋值） */
	private Long currentUserId;
	/** 当前用户角色（用于权限判断：超级管理员/管理员/普通用户） */
	private List<String> roleCodes;
	/** 操作IP */
	private String ip;
	/** 请求对象 */
	private HttpServletRequest request;
}

