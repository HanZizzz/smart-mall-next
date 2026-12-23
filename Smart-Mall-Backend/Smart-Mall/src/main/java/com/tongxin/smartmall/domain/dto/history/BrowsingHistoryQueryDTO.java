package com.tongxin.smartmall.domain.dto.history;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: BrowsingHistoryQueryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.history
 * @Date: 2026/4/20
 * @Description: 浏览历史查询DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "BrowsingHistoryQueryDTO", description = "浏览历史分页查询DTO")
public class BrowsingHistoryQueryDTO {

    @Schema(description = "页码（默认1）")
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @Schema(description = "每页大小（默认10）")
    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
    private Integer pageSize = 10;
}
