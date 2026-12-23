package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 管理端分类销量占比响应VO
 */
@Data
@Schema(description = "管理端分类销量占比响应VO")
public class DashboardCategoryRatioVo {

    @Schema(description = "占比明细项")
    private List<DashboardCategoryRatioItemVo> items;

    @Schema(description = "总值（count模式为总销量件数，amount模式为总销售额）")
    private BigDecimal total;
}
