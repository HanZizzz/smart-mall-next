package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

/**
 * @Description: 管理端用户详情请求BO
 */
@Data
public class AdminUserDetailBo {

    private Long userId;

    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
