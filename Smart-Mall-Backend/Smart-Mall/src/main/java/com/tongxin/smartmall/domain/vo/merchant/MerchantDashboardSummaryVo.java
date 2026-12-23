package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Title: MerchantDashboardSummaryVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/15
 * @Description: 商家仪表盘概览返回VO
 */
@Data
public class MerchantDashboardSummaryVo {
    private BigDecimal totalSales = BigDecimal.ZERO;
    private Long totalOrders = 0L;
    private Long totalCustomers = 0L;
    private Long totalProducts = 0L;
    private BigDecimal salesChangeRate = BigDecimal.ZERO;
    private BigDecimal ordersChangeRate = BigDecimal.ZERO;
    private BigDecimal customersChangeRate = BigDecimal.ZERO;
    private BigDecimal productsChangeRate = BigDecimal.ZERO;
}
