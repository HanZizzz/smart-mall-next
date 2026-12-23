package com.tongxin.smartmall.domain.bo.order;

import lombok.Data;

/**
 * @Title: OrderPayBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/3/5
 * @Description: 支付订单业务对象
 */
@Data
public class OrderPayBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 支付方式
     */
    private Integer paymentMethod;

    /**
     * 操作用户ID
     */
    private Long operatorId;

    /**
     * IP地址
     */
    private String ip;
}
