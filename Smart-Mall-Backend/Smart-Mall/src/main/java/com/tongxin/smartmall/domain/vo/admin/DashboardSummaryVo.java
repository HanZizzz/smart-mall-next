package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 管理端总览面板响应VO
 */
@Data
@Schema(description = "管理端总览面板响应VO")
public class DashboardSummaryVo {
    @Schema(description = "总订单数")
    private Long totalOrders;

    @Schema(description = "今日新增订单数")
    private Long todayNewOrders;

    @Schema(description = "总用户数")
    private Long totalUsers;

    @Schema(description = "今日新增用户数")
    private Long todayNewUsers;

    @Schema(description = "总营收金额")
    private BigDecimal totalRevenue;

    @Schema(description = "今日营收金额")
    private BigDecimal todayRevenue;

    @Schema(description = "系统总通知数")
    private Long totalNotifications;

    @Schema(description = "待处理事项数")
    private Long pendingTasks;
}
