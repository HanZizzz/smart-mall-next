package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: RecentSaleVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/16
 * @Description: 商家最近成交项返回VO
 */
@Data
public class RecentSaleVo {
    private String orderNo;
    private String productName;
    private BigDecimal amount;
    private String status;
    private LocalDateTime time;
}
