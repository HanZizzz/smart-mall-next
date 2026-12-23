package com.tongxin.smartmall.domain.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @Description: 管理端用户角色修改请求DTO
 */
@Data
@Schema(description = "管理端用户角色修改请求DTO")
public class AdminUserRoleModifyDTO {

    @NotNull(message = "roleIds不能为null")
    @Schema(description = "角色ID列表", example = "[1,2,3]")
    private List<Long> roleIds;
}
