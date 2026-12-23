package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: MerchantOrderDetailBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/16
 * @Description: 商家订单详情业务参数BO
 */
@Data
public class MerchantOrderDetailBo {
    private Long userId;
    private String orderNo;
    private Long productId;
}