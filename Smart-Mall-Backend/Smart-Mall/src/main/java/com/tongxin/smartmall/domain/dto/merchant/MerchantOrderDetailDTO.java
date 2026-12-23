package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: MerchantOrderDetailDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.merchant
 * @Date: 2026/4/16
 * @Description: 商家订单详情查询DTO
 */
@Data
public class MerchantOrderDetailDTO {

    @Schema(description = "订单号", example = "ORD1776259619889CE63B4C8")
    @NotBlank(message = "订单号不能为空！")
    private String orderNo;

    @Schema(description = "商品ID")
    @NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
    private Long productId;
}