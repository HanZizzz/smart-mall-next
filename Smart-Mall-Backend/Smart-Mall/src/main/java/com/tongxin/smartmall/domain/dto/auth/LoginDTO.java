package com.tongxin.smartmall.domain.dto.auth;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: LoginDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto
 * @Date: 2026/2/3 13:03
 * @Description: 登录数据传输类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {
	@NotBlank(message = ServiceExMessages.USERNAME_OR_MAIL_NOT_BLANK)
	private String account; // 可以为 username 或 email

	@NotBlank(message = ServiceExMessages.PASSWORD_NOT_BLANK)
	@Pattern(regexp = RegexConstants.PASSWORD, message = ValidationMessages.PASSWORD_INVALID)
	private String password;
}
