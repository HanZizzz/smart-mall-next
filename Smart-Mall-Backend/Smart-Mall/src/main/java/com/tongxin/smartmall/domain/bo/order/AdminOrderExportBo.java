package com.tongxin.smartmall.domain.bo.order;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: AdminOrderExportBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/4/20
 * @Description: 管理员导出订单筛选BO
 */
@Data
public class AdminOrderExportBo {

    private String ip;

    private List<Long> productId;

    private String orderNo;

    private Long userId;

    private Byte orderStatus;

    private Byte payStatus;

    private LocalDateTime paidTimeStart;

    private LocalDateTime paidTimeEnd;

    private LocalDateTime createTimeStart;

    private LocalDateTime createTimeEnd;
}
