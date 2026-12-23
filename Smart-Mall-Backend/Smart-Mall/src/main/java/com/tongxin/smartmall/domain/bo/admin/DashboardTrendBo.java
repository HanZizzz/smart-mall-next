package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import java.time.LocalDate;

/**
 * @Description: 管理端趋势图表请求BO
 */
@Data
public class DashboardTrendBo {
    private Integer days;
    private LocalDate startDate;
    private LocalDate endDate;
    private String granularity;
    private String mode;
    
    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
