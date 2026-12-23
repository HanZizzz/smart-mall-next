package com.tongxin.smartmall.domain.bo.tag;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: TagDictionaryQueryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.tag
 * @Date: 2026/3/11 10:35
 * @Description: 标签字典查询业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagDictionaryQueryBo {
    @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_NUM,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageNum = 1;

    @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
    @Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
            message = ValidationMessages.PAGE_NUM_INVALID)
    private Integer pageSize = 10;

    // 筛选条件
    private String tagType;    // 标签类型（精确查询）
    private String tagName;    // 标签名称（模糊查询）

    private String ip;         // 请求IP
}