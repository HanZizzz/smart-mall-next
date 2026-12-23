package com.tongxin.smartmall.domain.bo.admin;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * @Description: 管理端用户基础信息修改请求BO
 */
@Data
public class AdminUserModifyBo {

    private Long userId;

    private String username;
    private String nickname;
    private String email;
    private String phone;

    private String avatar;
    private MultipartFile avatarFile;

    private LocalDateTime updateTime;
    private String ip;
    private Long currentUserId;
    private HttpServletRequest request;
}
