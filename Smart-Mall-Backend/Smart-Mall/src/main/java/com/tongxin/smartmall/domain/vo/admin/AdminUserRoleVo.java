package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description: 管理端用户角色项VO
 */
@Data
@Schema(description = "管理端用户角色项VO")
public class AdminUserRoleVo {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色名称")
    private String roleName;
}
