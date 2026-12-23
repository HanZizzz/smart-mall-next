package com.tongxin.smartmall.domain.bo.auth;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: RegisterBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/2/1 14:18
 * @Description: 注册业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterBo {
	// 邮箱
	@Email(message = ValidationMessages.EMAIL_INVALID)
	private String email;

	// 用户验证码
	@NotBlank(message = ValidationMessages.CODE_IS_EMPTY)
	@Pattern(regexp = RegexConstants.VERIFICATION_CODE, message = ValidationMessages.CODE_INVALID)
	private String code;
	// ip地址
	private String ip;
	// 角色码列表
	private List<String> roleCodes;
	// 创建时间
	private LocalDateTime createTime;
	// 更新时间
	private LocalDateTime updateTime;
}
