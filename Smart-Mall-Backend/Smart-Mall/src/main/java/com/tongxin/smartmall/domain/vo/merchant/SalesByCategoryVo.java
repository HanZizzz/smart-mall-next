package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Title: SalesByCategoryVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/15
 * @Description: 商家分类销售占比返回VO
 */
@Data
public class SalesByCategoryVo {
    private String categoryName;
    private BigDecimal salesAmount = BigDecimal.ZERO;
    private Long orderCount = 0L;
    private BigDecimal proportion = BigDecimal.ZERO;
}
