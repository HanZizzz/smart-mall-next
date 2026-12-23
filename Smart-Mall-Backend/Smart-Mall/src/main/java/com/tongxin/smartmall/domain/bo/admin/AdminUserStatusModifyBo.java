package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

/**
 * @Description: 管理端用户状态修改请求BO
 */
@Data
public class AdminUserStatusModifyBo {

    private Long userId;
    private Byte status;

    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
