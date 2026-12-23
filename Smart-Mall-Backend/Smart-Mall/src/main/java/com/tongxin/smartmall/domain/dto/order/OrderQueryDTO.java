package com.tongxin.smartmall.domain.dto.order;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: OrderQueryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/3/10 15:30
 * @Description: 订单查询DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "OrderQueryDTO", description = "订单查询DTO")
public class OrderQueryDTO {

    @Schema(description = "订单状态（可选）")
    private Integer status;

    @Schema(description = "页码（默认1）")
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @Schema(description = "每页大小（默认10）")
    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
    private Integer pageSize = 10;
}
