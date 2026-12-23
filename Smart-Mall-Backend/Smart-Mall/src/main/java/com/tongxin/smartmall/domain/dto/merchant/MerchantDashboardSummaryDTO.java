package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @Title: MerchantDashboardSummaryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/15
 * @Description: 商家仪表盘概览查询DTO
 */
@Data
public class MerchantDashboardSummaryDTO {

    @Schema(description = "统计周期（day|week|month）", example = "month")
    @Pattern(regexp = "^(day|week|month)$", message = ValidationMessages.MERCHANT_DASHBOARD_PERIOD_INVALID)
    private String period = "month";
}
