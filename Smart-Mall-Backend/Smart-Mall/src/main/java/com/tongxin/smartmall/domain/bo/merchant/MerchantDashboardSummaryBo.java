package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: MerchantDashboardSummaryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/15
 * @Description: 商家仪表盘概览业务参数BO
 */
@Data
public class MerchantDashboardSummaryBo {
    private Long userId;

    private String period = "month";
}
