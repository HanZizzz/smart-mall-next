package com.tongxin.smartmall.domain.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description: 管理端用户分页查询请求DTO
 */
@Data
@Schema(description = "管理端用户分页查询请求DTO")
public class AdminUserPageDTO {

    @Schema(description = "页码，从1开始", example = "1")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "10")
    private Integer size = 10;

    @Schema(description = "关键词（用户名/邮箱/手机号）", example = "admin")
    private String keyword;

    @Schema(description = "用户状态：0禁用，1启用", example = "1")
    private Byte status;

    @Schema(description = "角色编码筛选", example = "ADMIN")
    private String roleCode;
}
