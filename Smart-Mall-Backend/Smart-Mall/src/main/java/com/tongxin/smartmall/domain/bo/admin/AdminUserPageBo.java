package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

/**
 * @Description: 管理端用户分页查询请求BO
 */
@Data
public class AdminUserPageBo {

    private Integer page;
    private Integer size;
    private String keyword;
    private Byte status;
    private String roleCode;

    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
