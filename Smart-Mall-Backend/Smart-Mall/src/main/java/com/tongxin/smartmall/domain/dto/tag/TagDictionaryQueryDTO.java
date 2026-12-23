package com.tongxin.smartmall.domain.dto.tag;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: TagDictionaryQueryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.tag
 * @Date: 2026/3/11 10:30
 * @Description: 标签字典查询DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagDictionaryQueryDTO {
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_NUM,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageSize = 10;

    // 标签类型（可选）
    private String tagType;

    // 标签名称（可选，模糊查询）
    private String tagName;
}