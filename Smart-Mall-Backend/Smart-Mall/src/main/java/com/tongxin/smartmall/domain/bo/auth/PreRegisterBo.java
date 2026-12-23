package com.tongxin.smartmall.domain.bo.auth;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: PreRegisterBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/1/28 16:20
 * @Description: 预注册业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreRegisterBo {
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

	// 用户验证码
	@NotBlank(message = ValidationMessages.CODE_IS_EMPTY)
	@Pattern(regexp = RegexConstants.VERIFICATION_CODE, message = ValidationMessages.CODE_INVALID)
	private String code;

	// 性别
	private Byte gender = 0;// '0:未知 1:男 2:女'
	// 出生日期
	private LocalDate birthday = null;
	// 状态
	private Byte status = 1;// '0:禁用 1:启用'
	// ip地址
	private String ip;
	// 角色码
	@NotEmpty
	private List<String> roleCodes;
	// 创建时间
	private LocalDateTime createTime;
	// 更新时间
	private LocalDateTime updateTime;
}
