package com.tongxin.smartmall.domain.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdViewDetailDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/3/12
 * @Description: 商品详情查询DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品详情查询请求参数")
public class PdViewDetailDTO {
    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "101")
    private Long productId;
}
