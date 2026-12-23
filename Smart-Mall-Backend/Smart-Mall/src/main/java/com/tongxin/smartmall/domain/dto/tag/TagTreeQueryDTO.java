package com.tongxin.smartmall.domain.dto.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @Title: TagTreeQueryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.tag
 * @Date: 2026/3/11 15:30
 * @Description: 标签树型查询DTO
 */
@Data
@Schema(description = "标签树型查询参数")
public class TagTreeQueryDTO {
    
    @Schema(description = "标签类型（可选）", example = "item")
    @Size(max = 50, message = "标签类型长度不能超过50个字符")
    private String tagType;
}
