package com.tongxin.smartmall.domain.bo.product;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdCategoryListBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/2/6 17:18
 * @Description: 获取所有商品分类业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryListBo {
	@NotNull(message = ValidationMessages.CATEGORY_PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_NUM,
			message = ValidationMessages.CATEGORY_PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.CATEGORY_PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_SIZE,
			message = ValidationMessages.CATEGORY_PAGE_SIZE_INVALID)
	private Integer pageSize = 1;

	private String ip;
	private HttpServletRequest request;
}
