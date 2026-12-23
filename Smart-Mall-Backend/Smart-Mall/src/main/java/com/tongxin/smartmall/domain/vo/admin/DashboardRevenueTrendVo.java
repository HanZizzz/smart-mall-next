package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 管理端营收趋势图响应VO
 */
@Data
@Schema(description = "管理端营收趋势图响应VO")
public class DashboardRevenueTrendVo {

    @Schema(description = "日期列表（X轴，如 ['04-12', '04-13']）")
    private List<String> dates;

    @Schema(description = "对应日期的营收金额列表（Y轴）")
    private List<BigDecimal> values;

    @Schema(description = "当前区间总营收")
    private BigDecimal totalRevenue;

    @Schema(description = "环比变化率（百分比值，如 12.34 表示 +12.34%）")
    private BigDecimal compareRate;
}
