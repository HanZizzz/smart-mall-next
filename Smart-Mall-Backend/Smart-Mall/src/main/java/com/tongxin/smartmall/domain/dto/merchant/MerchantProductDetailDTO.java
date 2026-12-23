package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: MerchantProductDetailDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/16
 * @Description: 商家商品详情查询DTO
 */
@Data
public class MerchantProductDetailDTO {

    @Schema(description = "商品ID")
    @NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
    private Long productId;
}