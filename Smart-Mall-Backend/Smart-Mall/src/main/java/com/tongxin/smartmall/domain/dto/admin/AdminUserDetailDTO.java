package com.tongxin.smartmall.domain.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description: 管理端用户详情请求DTO
 */
@Data
@Schema(description = "管理端用户详情请求DTO")
public class AdminUserDetailDTO {

    @Schema(description = "用户ID", example = "1")
    private Long userId;
}
