package com.tongxin.smartmall.domain.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: UserAddressVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.user
 * @Date: 2026/3/7 14:47
 * @Description: 用户地址VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressVo {

    /** 地址ID */
    private Long id;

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

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
