package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: SalesOverviewBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/15
 * @Description: 商家销售总览业务参数BO
 */
@Data
public class SalesOverviewBo {
    private Long userId;
    private String period = "month";
    private String groupBy = "week";
}
