package com.tongxin.smartmall.domain.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: OrderPayDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/3/5
 * @Description: 支付订单数据传输对象
 */
@Data
public class OrderPayDTO {

//    /**
//     * 订单号
//     */
//    @NotNull(message = "订单号不能为空")
//    private String orderNo;

    /**
     * 支付方式
     * 0-未支付，1-支付宝，2-微信支付，3-银行卡
     */
    @NotNull(message = "支付方式不能为空")
    private Integer paymentMethod;
}
