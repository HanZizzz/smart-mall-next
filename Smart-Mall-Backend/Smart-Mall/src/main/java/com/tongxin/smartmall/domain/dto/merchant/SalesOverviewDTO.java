package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @Title: SalesOverviewDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/15
 * @Description: 商家销售总览查询DTO
 */
@Data
public class SalesOverviewDTO {

    @Schema(description = "统计周期（month|week|year）", example = "month")
    @Pattern(regexp = "^(month|week|year)$", message = ValidationMessages.MERCHANT_DASHBOARD_PERIOD_INVALID)
    private String period = "month";

    @Schema(description = "分组维度（day|week|month）", example = "week")
    @Pattern(regexp = "^(day|week|month)$", message = ValidationMessages.MERCHANT_DASHBOARD_GROUP_BY_INVALID)
    private String groupBy = "week";
}
