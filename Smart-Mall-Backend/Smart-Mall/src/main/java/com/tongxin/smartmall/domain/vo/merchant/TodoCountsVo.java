package com.tongxin.smartmall.domain.vo.merchant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

/**
 * @Title: TodoCountsVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.merchant
 * @Date: 2026/4/15
 * @Description: 商家待办统计返回VO
 */
@Data
public class TodoCountsVo {
    private Long pendingShipmentCount = 0L;
    private Long refundingCount = 0L;
    private Long lowStockCount = 0L;
    private Long todayNewOrderCount = 0L;
    private IPage<MerchantTodoOrderVo> todoOrderPage;
}
