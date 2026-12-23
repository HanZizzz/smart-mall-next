package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: TodoCountsDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/15
 * @Description: 商家待办统计查询DTO
 */
@Data
public class TodoCountsDTO {

    @Schema(description = "页码（默认1）")
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @Schema(description = "每页大小（默认10）")
    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
    private Integer pageSize = 10;

    @Schema(description = "低库存阈值（默认10）")
    @Min(value = 0, message = "低库存阈值不能小于0")
    private Integer lowStockThreshold = 10;
}
