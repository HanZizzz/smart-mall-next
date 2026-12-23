package com.tongxin.smartmall.domain.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Description: 管理端用户状态修改请求DTO
 */
@Data
@Schema(description = "管理端用户状态修改请求DTO")
public class AdminUserStatusModifyDTO {

    @NotNull(message = "status不能为null")
    @Min(value = 0, message = "status只能是0或1")
    @Max(value = 1, message = "status只能是0或1")
    @Schema(description = "用户状态：0禁用，1启用", example = "1")
    private Byte status;
}
