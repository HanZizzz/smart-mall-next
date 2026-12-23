package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

/**
 * @Description: 管理端控制台大盘请求BO
 */
@Data
public class DashboardSummaryBo {
    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
