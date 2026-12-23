package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: TopSellingProductsBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/16
 * @Description: 商家热销商品业务参数BO
 */
@Data
public class TopSellingProductsBo {
    private Long userId;
    private String period = "month";
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
