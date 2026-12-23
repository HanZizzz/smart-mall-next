package com.tongxin.smartmall.domain.dto.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title: SimilarProductDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 相似商品查询DTO
 */
@Data
@Schema(description = "相似商品查询DTO")
public class SimilarProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "商品ID不能为空")
    @Min(value = 1, message = "商品ID必须大于0")
    @Schema(description = "商品ID")
    private Long productId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @Schema(description = "返回数量")
    private Integer limit;
}
