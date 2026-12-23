package com.tongxin.smartmall.domain.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @Title: AssociateTagsDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/3/5 22:00
 * @Description: 给商品关联标签的请求DTO
 */
@Data
public class AssociateTagsDTO {

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 标签ID列表
     */
    @NotEmpty(message = "标签ID列表不能为空")
    private List<Long> tagIds;
}
