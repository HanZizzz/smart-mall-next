package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: MerchantProductDetailBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/16
 * @Description: 商家商品详情业务参数BO
 */
@Data
public class MerchantProductDetailBo {
    private Long userId;
    private Long productId;
}