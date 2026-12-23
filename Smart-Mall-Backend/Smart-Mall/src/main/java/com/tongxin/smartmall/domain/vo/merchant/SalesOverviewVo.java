package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: SalesOverviewVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/15
 * @Description: 商家销售总览返回VO
 */
@Data
public class SalesOverviewVo {
    private List<String> categories;
    private List<BigDecimal> salesSeries;
    private List<Long> ordersSeries;
    private BigDecimal salesYAxisMax = BigDecimal.ZERO;
    private Long ordersYAxisMax = 0L;
}
