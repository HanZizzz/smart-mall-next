package com.tongxin.smartmall.domain.dto.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title: PersonalizedRecommendDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 个性化推荐查询DTO
 */
@Data
@Schema(description = "个性化推荐查询DTO")
public class PersonalizedRecommendDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @Schema(description = "返回数量")
    private Integer limit;
}
