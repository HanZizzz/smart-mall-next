package com.tongxin.smartmall.domain.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Title: UserInfoVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.user
 * @Date: 2026/3/7 10:00
 * @Description: 用户信息Vo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVo {
	private Long id;
	private String username;
	private String email;
	private String phone;
	private String nickname;
	private String avatar;// '头像URL'
	private Byte gender;// '0:未知 1:男 2:女'
	private LocalDate birthday;
	private Byte status;// '0:禁用 1:启用'
	private LocalDateTime createTime;
	private LocalDateTime lastLoginTime;
}
