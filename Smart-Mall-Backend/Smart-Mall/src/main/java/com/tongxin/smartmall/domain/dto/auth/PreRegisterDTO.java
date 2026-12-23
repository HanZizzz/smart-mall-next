package com.tongxin.smartmall.domain.dto.auth;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * @Title: PreRegisterDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto
 * @Date: 2026/1/31 19:01
 * @Description: 预注册数据传输类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreRegisterDTO {
	// 用户名
	@NotBlank(message = ValidationMessages.USERNAME_IS_EMPTY)
	@Pattern(regexp = RegexConstants.USERNAME, message = ValidationMessages.USERNAME_INVALID)
	private String username;

	// 密码
	@NotBlank(message = ValidationMessages.PASSWORD_IS_EMPTY)
	@Pattern(regexp = RegexConstants.PASSWORD, message = ValidationMessages.PASSWORD_INVALID)
	private String password;

	// 邮箱
	@Email(message = ValidationMessages.EMAIL_INVALID)
	private String email;

	// 手机号
	@NotBlank(message = ValidationMessages.PHONE_IS_EMPTY)
	@Pattern(regexp = RegexConstants.PHONE, message = ValidationMessages.PHONE_INVALID)
	private String phone;

	// 昵称
	@NotBlank(message = ValidationMessages.NICKNAME_IS_EMPTY)
	@Pattern(regexp = RegexConstants.NICKNAME, message = ValidationMessages.NICKNAME_INVALID)
	private String nickname;

	// 性别
	private Byte gender = 0;// '0:未知 1:男 2:女'
	// 出生日期
	private LocalDate birthday = null;
	@NotEmpty(message = ValidationMessages.ROLE_IS_EMPTY)
	private List<String> roleCodes;
}
