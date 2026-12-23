package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: MerchantTodoOrderVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/15
 * @Description: 商家待办订单分页项VO
 */
@Data
public class MerchantTodoOrderVo {
    private String orderNo;
    private Byte orderStatus;
    private BigDecimal amount;
    private LocalDateTime createTime;
    private String shippingName;
    private String shippingPhone;
}
