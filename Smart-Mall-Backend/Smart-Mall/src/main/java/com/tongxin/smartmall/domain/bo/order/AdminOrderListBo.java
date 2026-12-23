package com.tongxin.smartmall.domain.bo.order;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: AdminOrderListBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/4/9 9:25
 * @Description: 管理员查看所有订单列表BO
 */
@Data
public class AdminOrderListBo {
    // IP地址
    private String ip;
    // 商品列表
    private List<Long> productId;
    // 订单信息id列表
    private List<Long> orderInfoId;
    // 订单号
    private List<String> orderNo;
    // 订单状态
    private Byte orderStatus;
    // 支付时间
    private LocalDateTime paidTime;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}