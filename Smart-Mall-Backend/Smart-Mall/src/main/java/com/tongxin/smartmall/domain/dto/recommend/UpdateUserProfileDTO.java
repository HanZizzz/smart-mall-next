package com.tongxin.smartmall.domain.dto.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: UpdateUserProfileDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.recommend
 * @Date: 2026/3/7 8:33
 * @Description: 更新用户画像DTO
 */
@Data
@Schema(description = "更新用户画像请求参数")
public class UpdateUserProfileDTO {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "123")
    private Long userId;
}
