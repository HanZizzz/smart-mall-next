package com.tongxin.smartmall.domain.bo.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdTagViewAdminBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/3/11 08:35
 * @Description: 商品标签关联查询管理员业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdTagViewAdminBo {
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_NUM,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageSize = 10;

    // 筛选条件
    private Long productId;    // 商品ID（精确查询）
    private Long tagId;        // 标签ID（精确查询）

    private String ip;
}