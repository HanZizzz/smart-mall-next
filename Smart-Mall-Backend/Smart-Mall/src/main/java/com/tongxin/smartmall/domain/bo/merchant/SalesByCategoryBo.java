package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: SalesByCategoryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/15
 * @Description: 商家分类销售占比业务参数BO
 */
@Data
public class SalesByCategoryBo {
    private Long userId;
    private String period = "month";
}
