package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: RecentSalesBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/16
 * @Description: 商家最近成交流水业务参数BO
 */
@Data
public class RecentSalesBo {
    private Long userId;
    private String period = "month";
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
