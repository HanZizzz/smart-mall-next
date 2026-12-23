package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

import java.util.List;

/**
 * @Description: 管理端用户角色修改请求BO
 */
@Data
public class AdminUserRoleModifyBo {

    private Long userId;
    private List<Long> roleIds;

    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
