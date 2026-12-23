package com.tongxin.smartmall.domain.bo.user;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: UserAddressBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.user
 * @Date: 2026/3/7 14:45
 * @Description: 用户地址业务对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressBo {

    /** 地址ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 收件人姓名 */
    private String recipient;

    /** 联系电话 */
    private String phone;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 详细地址 */
    private String detailAddress;

    /** 是否默认地址（0:非默认 1:默认） */
    private Byte asDefault;

    /** 请求对象 */
    private HttpServletRequest request;

    /** IP地址 */
    private String ip;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
