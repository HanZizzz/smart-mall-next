package com.tongxin.smartmall.domain.bo.product;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: ProductViewDetailBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/3/12
 * @Description: 商品详情查询业务对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductViewDetailBo {
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    private String ip;
    
    private Long userId;
}
