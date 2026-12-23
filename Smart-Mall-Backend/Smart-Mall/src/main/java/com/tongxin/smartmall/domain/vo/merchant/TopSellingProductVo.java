package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Title: TopSellingProductVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/16
 * @Description: 商家热销商品项返回VO
 */
@Data
public class TopSellingProductVo {
    private Long productId;
    private String productName;
    private Long salesVolume = 0L;
    private BigDecimal revenue = BigDecimal.ZERO;
    private Long orders = 0L;
}
