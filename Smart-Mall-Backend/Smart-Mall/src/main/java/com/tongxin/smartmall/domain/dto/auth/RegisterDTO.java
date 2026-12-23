package com.tongxin.smartmall.domain.dto.auth;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: RegisterDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto
 * @Date: 2026/2/1 14:09
 * @Description: 注册数据传输类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDTO {
	// 邮箱
	@Email(message = ValidationMessages.EMAIL_INVALID)
	private String email;

	// 用户验证码
	@NotBlank(message = ValidationMessages.CODE_IS_EMPTY)
	@Pattern(regexp = RegexConstants.VERIFICATION_CODE, message = ValidationMessages.CODE_INVALID)
	private String code;
}
