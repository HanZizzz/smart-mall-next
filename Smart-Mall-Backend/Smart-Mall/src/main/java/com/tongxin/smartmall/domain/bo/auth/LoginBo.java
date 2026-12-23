package com.tongxin.smartmall.domain.bo.auth;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: LoginBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/2/3 13:07
 * @Description: 登录业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginBo {
	@NotBlank(message = ServiceExMessages.USERNAME_OR_MAIL_NOT_BLANK)
	private String account; // 可以为 username 或 email

	// 密码
	@NotBlank(message = ValidationMessages.PASSWORD_IS_EMPTY)
	@Pattern(regexp = RegexConstants.PASSWORD, message = ValidationMessages.PASSWORD_INVALID)
	private String password;

	// ip地址
	private String ip;
	// 登录时间
	private LocalDateTime loginTime;
}
