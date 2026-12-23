package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdTagViewAdminDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/3/11 08:30
 * @Description: 商品标签关联查询管理员DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdTagViewAdminDTO {
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_NUM,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageSize = 10;

    // 按商品ID筛选
    private Long productId;
    // 按标签ID筛选
    private Long tagId;
}