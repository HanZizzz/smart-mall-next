package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description: 管理端新增用户请求BO
 */
@Data
public class AdminUserCreateBo {

    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private Byte gender;
    private LocalDate birthday;
    private Byte status;
    private List<Long> roleIds;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
