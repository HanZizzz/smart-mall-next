package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @Description: 管理端用户分页响应VO
 */
@Data
@Schema(description = "管理端用户分页响应VO")
public class AdminUserPageVo {

    @Schema(description = "当前页码")
    private Integer page;

    @Schema(description = "每页数量")
    private Integer size;

    @Schema(description = "总条数")
    private Long total;

    @Schema(description = "总页数")
    private Integer totalPages;

    @Schema(description = "用户列表")
    private List<AdminUserItemVo> records;
}
