package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @Title: TopSellingProductsDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/16
 * @Description: 商家热销商品查询DTO
 */
@Data
public class TopSellingProductsDTO {

    @Schema(description = "统计周期（month|week|year）", example = "month")
    @Pattern(regexp = "^(month|week|year)$", message = ValidationMessages.MERCHANT_ANALYTICS_PERIOD_INVALID)
    private String period = "month";

    @Schema(description = "页码（默认1）")
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @Schema(description = "每页大小（默认10）")
    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
    private Integer pageSize = 10;
}
