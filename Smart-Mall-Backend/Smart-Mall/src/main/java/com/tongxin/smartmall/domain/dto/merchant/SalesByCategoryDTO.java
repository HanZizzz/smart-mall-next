package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @Title: SalesByCategoryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/15
 * @Description: 商家分类销售占比查询DTO
 */
@Data
public class SalesByCategoryDTO {

    @Schema(description = "统计周期（month|week|year）", example = "month")
    @Pattern(regexp = "^(month|week|year)$", message = ValidationMessages.MERCHANT_ANALYTICS_PERIOD_INVALID)
    private String period = "month";
}
