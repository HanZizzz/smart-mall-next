package com.tongxin.smartmall.domain.vo.order;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: AdminOrderExportExcelVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.order
 * @Date: 2026/4/20
 * @Description: 管理员订单导出Excel行VO
 */
@Data
public class AdminOrderExportExcelVo {

    @ExcelProperty("订单ID")
    private Long id;

    @ExcelProperty("订单号")
    private String orderNo;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("订单金额")
    private BigDecimal totalAmount;

    @ExcelProperty("支付状态")
    private Byte payStatus;

    @ExcelProperty("订单状态")
    private Byte orderStatus;

    @ExcelProperty("收货地址")
    private String shippingAddress;

    @ExcelProperty("收货人")
    private String receiverName;

    @ExcelProperty("联系电话")
    private String receiverPhone;

    @ExcelProperty("支付时间")
    private LocalDateTime paidTime;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
