package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 管理端分类销量占比项VO
 */
@Data
@Schema(description = "管理端分类销量占比项VO")
public class DashboardCategoryRatioItemVo {

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "统计值（count模式为销量件数，amount模式为销售额）")
    private BigDecimal value;

    @Schema(description = "占比（百分比值，如 25.67 表示 25.67%）")
    private BigDecimal ratio;
}
